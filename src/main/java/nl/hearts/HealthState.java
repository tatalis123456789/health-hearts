package nl.hearts;

public interface HealthState {
    void hearts$set(float health, float max, float absorption);
    float hearts$health();
    float hearts$max();
    float hearts$absorption();
}
