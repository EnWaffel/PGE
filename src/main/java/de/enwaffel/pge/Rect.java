package de.enwaffel.pge;

public record Rect(float x, float y, float w, float h) {

    public boolean intersects(Rect o) {
        return MathUtils.isIntersection(x, y, w, h, o.x, o.y, o.w, o.h);
    }

    public Rect scale(float scale) {
        return new Rect(x, y, w * scale, h * scale);
    }

    public Rect scaleCentered(float scale) {
        float newW = w * scale;
        float newH = h * scale;
        return new Rect(
                x + (w - newW) / 2f,
                y + (h - newH) / 2f,
                newW,
                newH
        );
    }

}
