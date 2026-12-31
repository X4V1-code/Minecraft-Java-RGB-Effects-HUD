uniform sampler2D ImageSampler;
layout(std140) uniform ImageParams {
    vec4 ImageStyle; // strength, tile width, tile height, placement
    vec4 ImageScreen; // framebuffer width and height
};
vec4 hudImage() {
    vec2 p = vec2(gl_FragCoord.x, ImageScreen.y-gl_FragCoord.y);
    vec2 uv = ImageStyle.w < .5 ? fract(p / max(vec2(1),ImageStyle.yz)) : clamp(p/max(vec2(1),ImageScreen.xy),0.0,0.99999);
    return texture(ImageSampler,uv);
}
float hudBrightness(vec3 rgb) {
    return max(.18,pow(max(max(rgb.r,rgb.g),rgb.b),.70));
}
