package com.test.spotify;

import java.util.*;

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

class SequenceTestRefactoredWithSingleLoop {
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
        //configurable sequence size we are looking for
        private final int TARGET_SEQUNCE_SIZE = 3;

        public void findAndPrint(final List<String> input) {
            //YOUR CODE HERE
            getCountedSequences(input)
                    .forEach(
                            (sequence, count) ->
                            {
                                if (count > 1) {
                                    System.out.println(sequence + " " + count);
                                }
                            });
        }

        private Map<String, Integer> getCountedSequences(List<String> songPlaysCsv) {
            List<SongPlay> songPlays = songPlaysCsv.stream().map(SongPlay::fromCsv).toList();
            return processSequencesForAllUsers(songPlays);
        }

        private Map<String, Integer> processSequencesForAllUsers(List<SongPlay> songPlays) {
            //Collections, working list sequence by user, record of processed sequences by user, final total with instance count for each sequence
            Map<String, LinkedList<String>> workingUsersSequence = new HashMap<>();
            Map<String, List<String>> processedUsersSequences = new HashMap<>();
            Map<String, Integer> numberOfUsersWithSequence = new HashMap<>();

            for (SongPlay songPlay : songPlays) {
                LinkedList<String> currentUsersWorkingSequence = addSongToUsersSequence(songPlay, workingUsersSequence);
                if (currentUsersWorkingSequence.size() == TARGET_SEQUNCE_SIZE) {
                    String currentSequence = getSequenceAsString(workingUsersSequence, songPlay);
                    //if this sequence is new to this user, add it to user history and increment final sequence count
                    List<String> processedSequences = getOrCreateProcessedList(songPlay, processedUsersSequences);
                    if (!processedSequences.contains(currentSequence)) {
                        processedUsersSequences.get(songPlay.user())
                                                    .add(currentSequence);
                        addOrIncrementSequenceCount(currentSequence, numberOfUsersWithSequence);
                    }
                }
            }

            return numberOfUsersWithSequence;
        }

        private LinkedList<String> addSongToUsersSequence(SongPlay songPlay, Map<String, LinkedList<String>> currentUsersSequence) {
            LinkedList<String>  currentUsersWorkingSequence = getUsersWorkingSequence(songPlay, currentUsersSequence);

            if (currentUsersWorkingSequence.size() == TARGET_SEQUNCE_SIZE) {
                currentUsersWorkingSequence.poll();
            }
            currentUsersWorkingSequence.add(songPlay.song());

            return currentUsersWorkingSequence;
        }

        private static LinkedList<String> getUsersWorkingSequence(SongPlay songPlay, Map<String, LinkedList<String>> currentUsersSequence) {
            return currentUsersSequence.computeIfAbsent(songPlay.user(), k -> new LinkedList<String>());
        }

        private String getSequenceAsString(Map<String, LinkedList<String>> workingUsersSequence, SongPlay songPlay) {
            return String.join(",", workingUsersSequence.get(songPlay.user()));
        }

        private void addOrIncrementSequenceCount(String currentSequence, Map<String, Integer> mapOfSequenceInstances) {
            if(mapOfSequenceInstances.containsKey(currentSequence)){
                incrementCount(currentSequence, mapOfSequenceInstances);
            }else{
                mapOfSequenceInstances.put(currentSequence, 1);
            }

        }

        private void incrementCount(String currentSequence, Map<String, Integer> mapOfSequenceInstances) {
            int incrementedCount = mapOfSequenceInstances.get(currentSequence) + 1;
            mapOfSequenceInstances.put(currentSequence, incrementedCount);
        }

    }

    private static List<String> getOrCreateProcessedList(SongPlay songPlay, Map<String, List<String>> alreadyProcessedUsersSequences) {
        List<String> processedSequences = alreadyProcessedUsersSequences.get(songPlay.user());
        if(processedSequences == null){
            processedSequences = new ArrayList<>();
            alreadyProcessedUsersSequences.put(songPlay.user(), processedSequences);
        }
        return processedSequences;
    }
}
