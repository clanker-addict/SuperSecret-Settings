#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

out vec4 fragColor;

#define oneTexel (1.0 / InSize)

void main() {
    fragColor = vec4(texture(InSampler, vec2(texCoord.x, 1.0 - texCoord.y)).rgb, 1.0);
}
