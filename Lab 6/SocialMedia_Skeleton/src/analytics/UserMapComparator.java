package analytics;

import java.util.Comparator;
import java.util.Map;
import model.User;

/** Sorts users by a count stored in a map, treating missing counts as zero. */
public class UserMapComparator implements Comparator<User> {

    private final Map<Integer, Integer> counts;

    public UserMapComparator(Map<Integer, Integer> counts) {
        this.counts = counts;
    }

    @Override
    public int compare(User first, User second) {
        int firstCount = counts.containsKey(first.getId()) ? counts.get(first.getId()) : 0;
        int secondCount = counts.containsKey(second.getId()) ? counts.get(second.getId()) : 0;
        int result = Integer.compare(firstCount, secondCount);
        // Use the user ID only to make ties consistent between runs.
        return result != 0 ? result : Integer.compare(first.getId(), second.getId());
    }
}
