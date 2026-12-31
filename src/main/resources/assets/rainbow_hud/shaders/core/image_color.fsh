#version 330

// Can't moj_import in things used during startup, when resource packs don't exist.
// This is a copy of dynamicimports.glsl
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec4 vertexColor;

#moj_import <rainbow_hud:image.glsl>

out vec4 fragColor;

void main() {
    vec4 color = vertexColor;
    if (color.a == 0.0) {
        discard;
    }
    vec4 photo=hudImage();
    color.rgb=mix(color.rgb,photo.rgb*.58,ImageStyle.x*photo.a);
    fragColor = color * ColorModulator;
}
