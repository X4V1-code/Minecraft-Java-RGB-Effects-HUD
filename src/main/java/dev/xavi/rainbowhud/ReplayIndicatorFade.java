package dev.xavi.rainbowhud;
/** Track only visibly drawn recording indicators, never the recorder or game state. */
public final class ReplayIndicatorFade {
 private static Object owner;
 private static long since,lastDraw;
 public static void enter(Object indicator){if(owner!=indicator){owner=indicator;since=lastDraw=0;}}
 public static int opacity(){
  var s=HudConfig.settings;
  if(!s.replayIndicatorFade){since=lastDraw=0;return 100;}
  long now=System.nanoTime();
  if(since==0||now-lastDraw>2_000_000_000L)since=now;
  lastDraw=now;
  return fadeOpacity((now-since)/1e9,s.replayFadeDelaySeconds,s.replayFadeDurationSeconds,s.replayIndicatorOpacity);
 }
 public static int fadeOpacity(double elapsed,int delay,int duration,int target){
  if(elapsed<delay)return 100;
  if(duration<=0)return target;
  double t=Math.max(0,Math.min(1,(elapsed-delay)/duration));t=t*t*(3-2*t);
  return (int)Math.round(100+(target-100)*t);
 }
}
