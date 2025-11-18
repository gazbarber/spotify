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

class Spotify {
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
        //data structure for triples, get all songs by user (keep order) and then interate over list to generate triples, add this to a new collection that can be inremented

        public void findAndPrint(final List<String> input) {
            //YOUR CODE HERE
            getCountedTriplets(input)
                    .forEach(
                    (s, count) ->
                                        {if (count>1) {
                                            System.out.println(s + " " + count);
                                        }});
        }

        private Map<String, Integer> getCountedTriplets(List<String> userPlays) {
            Set<String> uniqueUsers = userPlays.stream().map(t -> t.split(",")[0]).collect(Collectors.toSet());
            return getAllSongsPlayedForUserInOrder(userPlays, uniqueUsers);
        }

        private Map<String, Integer> getAllSongsPlayedForUserInOrder(List<String> userPlays, Set<String> uniqueUsers) {
            Map<String, Integer> countedTriplets = new HashMap<>();
            for (String user : uniqueUsers) {
                Set<String> triplesForUser = getUniqueTripletsforUserInOrder(userPlays, user);
                //for each triplesForUser tripplet see if exist in map, increment if so otherwise insert with value 1
                for (String tripple : triplesForUser) {
                    if (countedTriplets.containsKey(tripple)) {
                        countedTriplets.put(tripple, incrementCount(tripple, countedTriplets));
                    } else {
                        countedTriplets.put(tripple, 1);
                    }
                }
            }

            return countedTriplets;
        }

        private Set<String> getUniqueTripletsforUserInOrder(List<String> userPlays, String uniqueUser) {
            Set<String> songPlaysForSpecifiedUser = new HashSet<>();

            List<String> usersSongs = userPlays.stream().filter(t -> t.split(",")[0].equals(uniqueUser)).toList();
            if (usersSongs.size() >= 3) {
                LinkedList<String> threeSongs = new LinkedList<>();
                threeSongs.add(getSong(usersSongs, 0));
                threeSongs.add(getSong(usersSongs,1));
                for (int i = 2; i < usersSongs.size(); i++) {
                    threeSongs.add(getSong(usersSongs, i));
                    songPlaysForSpecifiedUser.add(String.join(",", threeSongs));
                    threeSongs.poll();
                }
            }
            return songPlaysForSpecifiedUser;
        }

        private static String getSong(List<String> usersSongs, int index) {
            return usersSongs.get(index).split(",")[1];
        }

        private static Integer incrementCount(String r, Map<String, Integer> countedTriplets) {
            return countedTriplets.get(r) + 1;
        }
    }
}
