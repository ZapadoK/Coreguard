import java.awt.Color;
import java.awt.Graphics2D;

/** A tiny glowing spark used for explosions. */
public class Particle extends GameObject {
    private double vx;
    private double vy;
    private double life;
    private final double maxLife;
    private final Color color;
    private final int size;

    public Particle(double x, double y, double vx, double vy, double life, Color color, int size) {
        super(x, y);
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.size = size;
    }

    @Override
    public void update(double dt) {
        setPosition(getX() + vx * dt, getY() + vy * dt);
        double drag = Math.max(0, 1 - 2.2 * dt);
        vx *= drag;
        vy *= drag;
        life -= dt;
        if (life <= 0) kill();
    }

    @Override
    public void draw(Graphics2D g) {
        int a = (int) (255 * Math.max(0, life / maxLife));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        int s = Math.max(1, (int) (size * (0.4 + 0.6 * life / maxLife)));
        g.fillOval((int) getX() - s / 2, (int) getY() - s / 2, s, s);
    }
}
