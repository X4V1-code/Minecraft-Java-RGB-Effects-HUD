#version 330

// Can't moj_import in things used during startup, when resource packs don't exist.
// This is a copy of dynamicimports.glsl
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

#moj_import <rainbow_hud:image.glsl>

out vec4 fragColor;

void main() {
    vec4 tex=texture(Sampler0,texCoord0);
    vec4 photo=hudImage();
    vec3 base=tex.rgb/max(tex.a,0.001);
    vec3 result=mix(base,photo.rgb*hudBrightness(base),ImageStyle.x*photo.a*vertexColor.r);
    vec4 color=vec4(result*vertexColor.g*tex.a*vertexColor.a,tex.a*vertexColor.a);
    if (color.a == 0.0) {
        discard;
    }
    fragColor = color * ColorModulator;
}
