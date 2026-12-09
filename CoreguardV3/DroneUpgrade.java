public class DroneUpgrade extends BaseUpgrade {
    public DroneUpgrade() { super("Orbital Drone", UpgradeCategory.COMBAT, 500, 2.5, Core.MAX_DRONES); }
    @Override protected void applyEffect(Core core) { core.addDrone(); }
    @Override public String getDescription() { return "+1 drone orbiting the core (half damage)"; }
}
