package fr.polytech.mnia;

public interface BanditStrategy {

    String selectFilm();

    void update(String film, int reward);

    String getName();
}
