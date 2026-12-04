package pw.rxj.iron_quarry.render;

public class TexturePosition {
    public final int u;
    public final int v;
    public final int width;
    public final int height;

    private TexturePosition(int u, int v, int width, int height) {
        this.u = u;
        this.v = v;
        this.width = width;
        this.height = height;
    }

    public static TexturePosition of(int u, int v, int width, int height) {
        return new TexturePosition(u, v, width, height);
    }
}
