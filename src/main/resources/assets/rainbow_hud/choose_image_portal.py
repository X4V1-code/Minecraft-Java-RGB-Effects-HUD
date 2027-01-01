# Standard XDG Desktop Portal file chooser. Runs only on Linux with Python/GIO.
# The portal exposes only the document the player selects; no sandbox permissions are changed.
import base64
import os
import sys
import uuid
from gi.repository import Gio, GLib

service = 'org.freedesktop.portal.Desktop'
root = '/org/freedesktop/portal/desktop'
connection = Gio.bus_get_sync(Gio.BusType.SESSION, None)
token = 'rgbhud_' + uuid.uuid4().hex
sender = connection.get_unique_name().lstrip(':').replace('.', '_')
expected = root + '/request/' + sender + '/' + token
loop = GLib.MainLoop()
state = {'handle': expected, 'finished': False, 'result': 'CANCEL'}
patterns = [(0, glob) for ext in ('webp', 'png', 'jpg', 'jpeg', 'gif', 'bmp') for glob in ('*.' + ext, '*.' + ext.upper())]
options = {
    'handle_token': GLib.Variant('s', token),
    'multiple': GLib.Variant('b', False),
    'directory': GLib.Variant('b', False),
    'modal': GLib.Variant('b', True),
    'accept_label': GLib.Variant('s', 'Use image'),
    'filters': GLib.Variant('a(sa(us))', [('Images (WebP, PNG, JPEG, GIF, BMP)', patterns), ('All files', [(0, '*')])]),
}
if len(sys.argv) > 1 and os.path.isdir(sys.argv[1]):
    options['current_folder'] = GLib.Variant('ay', os.fsencode(sys.argv[1]) + b'\0')

def on_response(conn, sender_name, object_path, interface, signal, args):
    if object_path not in (expected, state['handle']):
        return
    code, result = args.unpack()
    state['finished'] = True
    if code == 0:
        uris = result.get('uris', [])
        if isinstance(uris, GLib.Variant):
            uris = uris.unpack()
        if uris:
            path = Gio.File.new_for_uri(uris[0]).get_path()
            if path:
                state['result'] = 'OK:' + base64.b64encode(os.fsencode(path)).decode('ascii')
            else:
                state['result'] = 'ERROR:Choose a local image file.'
    elif code != 1:
        state['result'] = 'ERROR:File chooser closed without selecting an image.'
    loop.quit()

subscription = connection.signal_subscribe(service, 'org.freedesktop.portal.Request', 'Response', None, None, Gio.DBusSignalFlags.NONE, on_response)
try:
    reply = connection.call_sync(service, root, 'org.freedesktop.portal.FileChooser', 'OpenFile', GLib.Variant('(ssa{sv})', ('', 'Choose local HUD image', options)), GLib.VariantType.new('(o)'), Gio.DBusCallFlags.NONE, 15000, None)
    state['handle'] = reply.unpack()[0]
    def timeout():
        state['result'] = 'ERROR:Image chooser timed out. Try again.'
        try:
            connection.call_sync(service, state['handle'], 'org.freedesktop.portal.Request', 'Close', None, None, Gio.DBusCallFlags.NONE, 2000, None)
        except Exception:
            pass
        loop.quit()
        return False
    if not state['finished']:
        GLib.timeout_add_seconds(240, timeout)
        loop.run()
    print(state['result'], flush=True)
finally:
    connection.signal_unsubscribe(subscription)
