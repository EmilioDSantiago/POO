public class BasicWindow {

    public final int MIN_WIDTH = 10;
    public final int MIN_HEIGHT = 15;
    protected int x, y, width, height;

    public BasicWindow(int x, int y, int width, int height){
        this.x = x < 0 ? 0 : x;
        this.y = y < 0 ? 0 : y;
    }
}
