public class DroneUpgrade extends BaseUpgrade {
    public DroneUpgrade() { super("Orbital Drone", 200, 2.1, Core.MAX_DRONES); }

    @Override protected void applyEffect(Core core) { core.addDrone(); }
    @Override public String getDescription() { return "+1 drone orbiting the core (shoots for half damage)"; }
}
