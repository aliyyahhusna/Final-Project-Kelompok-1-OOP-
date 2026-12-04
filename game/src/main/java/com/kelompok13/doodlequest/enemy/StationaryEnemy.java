package com.kelompok13.doodlequest.enemy;

public class StationaryEnemy extends Enemy {

    private final MovementStrategy movementStrategy;

    public StationaryEnemy(double x, double y) {
        this(x, y, false);
    }

    public StationaryEnemy(
            double x,
            double y,
            boolean patrol
    ) {
        super(x, y, EnemyType.STATIONARY);

        if (patrol) {
            movementStrategy = new FreeRoamMovement(
                    x, y,
                    120, 55,
                    0.85
            );
        } else {
            movementStrategy = new StationaryMovement();
        }
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }

        movementStrategy.move(this, dt);
    }
}