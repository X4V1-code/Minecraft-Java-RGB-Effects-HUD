layout(std140) uniform WaveParams {
    vec4 Wave; // phase, saturation, wavelength in framebuffer pixels, direction
    vec4 WaveScreen; // framebuffer height
};
vec3 waveRgbFull() {
    float p = Wave.w < 0.5 ? gl_FragCoord.x : Wave.w < 1.5 ? -gl_FragCoord.x : Wave.w < 2.5 ? WaveScreen.x-gl_FragCoord.y : gl_FragCoord.y-WaveScreen.x;
    float hue = fract(p / max(1.0, Wave.z) - Wave.x);
    vec3 rgb = clamp(abs(fract(hue + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
    return rgb;
}

vec3 waveRgb(){return mix(vec3(1.0),waveRgbFull(),Wave.y);}
