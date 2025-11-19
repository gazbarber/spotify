package com.test.spotify;

import java.util.*;
import java.util.stream.Collectors;

/**
 Imagine a list of track plays logged by Spotify users across the world. Given a comma-separated ordered list of these events, of the form:

 user_id, track_id, timestamp

 Write a program to compute the most common three-play sequence, and the number of times that sequence was played on Spotify. A three play sequence is defined as three songs played in a row.

 For the inputs below, the output would be:

 Output: (ShapeOfYou, Perfect, Thunder), 2

 because both daniel and martin played the three song sequence (ShapeOfYou, Perfect, Thunder)
 */
//daniel -> [ShapeOfYou, Perfect, Thunder, Despacito]
//martin -> [ShapeOfYou, ShapeOfYou, Despacito, ShapeOfYou, Perfect, Thunder]

class SequenceTestRefactoredWithRecords {
    // Example data
    static final List<String> INPUT = Arrays.asList(
            "daniel,ShapeOfYou,1519753867",
            "daniel,Perfect,1519753868",
            "martin,ShapeOfYou,1519753869",
            "daniel,Thunder,1519753870",
            "martin,ShapeOfYou,1519753871",
            "martin,Despacito,1519753872",
            "martin,ShapeOfYou,1519753873",
            "martin,Perfect,1519753874",
            "daniel,Despacito,1519753875",
            "martin,Thunder,1519753875"
    );

    public static void main(String[] args) {
        new CommonSequenceFinder().findAndPrint(INPUT);
    }

    /**
     * Class to customize
     */
    static class CommonSequenceFinder {
        //data structure for triples, get all songs by user (keep order) and then iterate over list to generate triples, add this to a new collection that can be incremented

        public void findAndPrint(final List<String> input) {
            //YOUR CODE HERE
            getCountedSequences(input)
                    .forEach(
                    (s, count) ->
                                        {if (count>1) {
                                            System.out.println(s + " " + count);
                                        }});
        }

        private Map<String, Integer> getCountedSequences(List<String> songPlaysCsv) {
            List<SongPlay> songPlays = songPlaysCsv.stream().map(SongPlay::fromCsv).toList();
            Set<String> uniqueUsers = songPlays.stream().map(SongPlay::user).collect(Collectors.toSet());
            return getSequencesForAllUsers(songPlays, uniqueUsers);
        }

        private Map<String, Integer> getSequencesForAllUsers(List<SongPlay> songPlays, Set<String> uniqueUsers) {
            Map<String, Integer> countedSequences = new HashMap<>();
            for (String user : uniqueUsers) {
                Set<String> triplesForUser = getUniqueSequencesforAUser(songPlays, user);
                //for each triplesForUser sequence see if exist in map, increment if so otherwise insert with value 1
                for (String triple : triplesForUser) {
                    if (countedSequences.containsKey(triple)) {
                        countedSequences.put(triple, incrementCount(triple, countedSequences));
                    } else {
                        countedSequences.put(triple, 1);
                    }
                }
            }

            return countedSequences;
        }

        private Set<String> getUniqueSequencesforAUser(List<SongPlay> songPlays, String uniqueUser) {
            //only care for a specific ordered triple/sequence of songs one per user (Set)
            Set<String> songPlaysForSpecifiedUser = new HashSet<>();

            List<SongPlay> usersSongs = songPlays.stream().filter(play -> play.user().equals(uniqueUser)).toList();
            if (usersSongs.size() >= 3) {
                LinkedList<String> threeSongsTripplet = new LinkedList<>();
                threeSongsTripplet.add(usersSongs.get(0).song());
                threeSongsTripplet.add(usersSongs.get(1).song());
                for (int i = 2; i < usersSongs.size(); i++) {
                    threeSongsTripplet.add(usersSongs.get(i).song());
                    songPlaysForSpecifiedUser.add(String.join(",", threeSongsTripplet));
                    threeSongsTripplet.poll();
                }
            }
            return songPlaysForSpecifiedUser;
        }


        private static Integer incrementCount(String sequenceOfSongs, Map<String, Integer> countedSequences) {
            return countedSequences.get(sequenceOfSongs) + 1;
        }

    }
}
