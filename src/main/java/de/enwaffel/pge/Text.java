package de.enwaffel.pge;

import processing.core.PApplet;
import processing.core.PFont;
import processing.core.PGraphics;
import processing.core.PVector;

public class Text extends Tweenable implements SceneObject {

    public PVector pos = new PVector();
    public PVector size = new PVector();
    public PVector scale = new PVector(1f, 1f);
    public PVector origin = new PVector(0.5f, 0.5f);
    public float rotation = 0;
    public Camera camera = null;
    public boolean visible = true;
    public Color paintColor = new Color(1.0f);
    public Color strokeColor = new Color(0.0f, 0.0f);
    public float strokeSize = 0;

    private String text = "";
    private float textSize = 12f;
    private float ascent;
    private PFont font = null;

    public Text() {}

    public Text(String text) {
        setText(text);
    }

    public Text(String text, PFont font) {
        this.font = font;
        setText(text);
    }

    public Text(String text, float size) {
        this.textSize = size;
        setText(text);
    }

    public Text(String text, PFont font, float size) {
        this.textSize = size;
        this.font = font;
        setText(text);
    }

    private void calcTextSize() {
        PGraphics pg = Game.APP.g;

        PFont oldFont = pg.textFont;
        float oldSize = pg.textSize;

        if (font != null) pg.textFont(font);
        pg.textSize(textSize);
        ascent = pg.textAscent();
        size = new PVector(pg.textWidth(text), ascent + pg.textDescent());

        if (oldFont != null) pg.textFont(oldFont);
        pg.textSize(oldSize);
    }

    @Override
    public void draw(DrawContext ctx) {
        if (!visible) return;

        PGraphics pg = ctx.pg();

        pg.push();
        pg.translate(pos.x, pos.y);
        pg.scale(scale.x, scale.y);
        pg.rotate(PApplet.radians(rotation));
        pg.translate(-(size.x * origin.x), -(size.y * origin.y));

        PFont oldFont = pg.textFont;
        float oldSize = pg.textSize;

        if (font != null) pg.textFont(font);
        pg.textSize(textSize);
        paintColor.applyFill(pg);

        if (strokeSize > 0) {
            strokeColor.applyStroke(pg);
            pg.strokeWeight(strokeSize);
        } else {
            pg.noStroke();
        }

        pg.text(text, 0, ascent);

        if (oldFont != null) pg.textFont(oldFont);
        pg.textSize(oldSize);

        pg.pop();
    }

    @Override
    public void update(float delta) {
        super.update(delta);
    }

    public void tweenPosition(float targetX, float targetY, float duration, Easing.EasingFunc func) {
        startTween(new Tween(
                new float[]{ targetX, targetY },
                duration,
                func,
                v -> {
                    pos.x = v[0];
                    pos.y = v[1];
                },
                () -> new float[]{ pos.x, pos.y }
        ));
    }

    public void tweenScale(float targetX, float targetY, float duration, Easing.EasingFunc func) {
        startTween(new Tween(
                new float[]{ targetX, targetY },
                duration,
                func,
                v -> {
                    scale.x = v[0];
                    scale.y = v[1];
                },
                () -> new float[]{ scale.x, scale.y }
        ));
    }

    public void tweenRotation(float target, float duration, Easing.EasingFunc func) {
        startTween(new Tween(
                new float[]{ target },
                duration,
                func,
                v -> rotation = v[0],
                () -> new float[]{ rotation }
        ));
    }

    public void setText(String text) {
        this.text = text;
        calcTextSize();
    }

    public String getText() {
        return text;
    }

    public void setTextSize(float size) {
        this.textSize = size;
        calcTextSize();
    }

    public void setFont(PFont font) {
        this.font = font;
        calcTextSize();
    }

    public float getTextSize() {
        return textSize;
    }

    public PFont getFont() {
        return font;
    }

    @Override
    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    @Override
    public Camera getCamera() {
        return camera;
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public void setPosition(PVector pos) {
        this.pos = pos;
    }

    @Override
    public PVector getPosition() {
        return pos;
    }

    public void setCenter(PVector worldCenter) {
        pos = new PVector(
                worldCenter.x + size.x * (origin.x - 0.5f),
                worldCenter.y + size.y * (origin.y - 0.5f)
        );
    }

    public PVector getCenter() {
        return new PVector(
                pos.x + size.x * (0.5f - origin.x),
                pos.y + size.y * (0.5f - origin.y)
        );
    }

    public void center(Axis axis) {
        PVector target = getCenter();
        if (axis.equals(Axis.X) || axis.equals(Axis.XY)) target.x = Game.APP.width / 2f;
        if (axis.equals(Axis.Y) || axis.equals(Axis.XY)) target.y = Game.APP.height / 2f;
        setCenter(target);
    }

    @Override
    public void onKeyPress(char key) {}

    @Override
    public void onKeyRelease(char key) {}

    @Override
    public void onMousePress(int button) {}

    @Override
    public void onMouseRelease(int button) {}

    @Override
    public void onMouseMove(float x, float y) {}

    @Override
    public void onMouseWheel(float distance) {}

}
