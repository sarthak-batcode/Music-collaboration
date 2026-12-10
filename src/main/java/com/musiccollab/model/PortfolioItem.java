package com.musiccollab.model;

public class PortfolioItem {

    private int id;
    private int musicianId;
    private String type;        // SONG or ALBUM
    private String title;
    private String genre;
    private int releaseYear;
    private String description;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMusicianId() { return musicianId; }
    public void setMusicianId(int musicianId) { this.musicianId = musicianId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
