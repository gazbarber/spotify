package com.test.spotify;

public record SongPlay(String user, String song, String timeStamp) {

    public static SongPlay fromCsv(String csv) {
        return new SongPlay(csv.split(",")[0],csv.split(",")[1], csv.split(",")[2]);
    }
}
