#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 point) {
    return fract(sin(dot(point, vec2(127.1, 311.7))) * 43758.5453123);
}

void main() {
    vec2 uv = texCoord;

    // Slight horizontal tape wobble, varying in broad horizontal bands.
    float band = floor(uv.y * 180.0);
    float wobble = (hash(vec2(band, 19.0)) - 0.5) * 0.0022;
    uv.x = clamp(uv.x + wobble, 0.001, 0.999);

    // Mild RGB misregistration and soft scanlines, kept subtle for readability.
    vec3 color;
    color.r = texture(DiffuseSampler, clamp(uv + vec2(0.0011, 0.0), 0.001, 0.999)).r;
    color.g = texture(DiffuseSampler, uv).g;
    color.b = texture(DiffuseSampler, clamp(uv - vec2(0.0011, 0.0), 0.001, 0.999)).b;

    float scanline = 0.965 + 0.035 * sin(uv.y * 1500.0);
    float grain = (hash(floor(uv * vec2(1280.0, 720.0))) - 0.5) * 0.025;
    float luma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(luma), color, 0.88);
    color = color * scanline + grain;

    // A restrained warm cast and soft edge falloff sell the analog tape look.
    color *= vec3(1.025, 1.0, 0.965);
    vec2 centered = abs(texCoord - 0.5) * 2.0;
    float vignette = 1.0 - 0.12 * dot(centered * centered, vec2(0.5));
    color *= vignette;

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
