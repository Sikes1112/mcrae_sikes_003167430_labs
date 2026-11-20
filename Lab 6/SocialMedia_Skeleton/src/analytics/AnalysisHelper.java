package analytics;

import data.DataStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import model.Comment;
import model.Post;
import model.User;

/** Answers the seven social-media analytics questions using the starter data model. */
public class AnalysisHelper {

    // Q1: Average likes per comment (not rounded to a whole number).
    public void getAverageLikesPerComments() {
        Map<Integer, Comment> comments = DataStore.getInstance().getComments();
        int totalLikes = 0;
        for (Comment comment : comments.values()) {
            totalLikes += comment.getLikes();
        }
        double average = comments.isEmpty() ? 0.0 : (double) totalLikes / comments.size();
        System.out.println("Q1 - Average likes per comment: " + average);
    }

    // Q2: Find the post containing the single most-liked comment.
    public void getPostWithMostLikedComment() {
        Comment mostLiked = null;
        for (Comment comment : DataStore.getInstance().getComments().values()) {
            if (mostLiked == null || comment.getLikes() > mostLiked.getLikes()
                    || (comment.getLikes() == mostLiked.getLikes()
                    && comment.getId() < mostLiked.getId())) {
                mostLiked = comment;
            }
        }
        Post post = mostLiked == null ? null
                : DataStore.getInstance().getPosts().get(mostLiked.getPostId());
        System.out.println("Q2 - Post with the most-liked comment: "
                + (post == null ? "No post found" : post.getPostId()));
    }

    // Q3: Find the post with the greatest number of comments.
    public void getPostWithMostComments() {
        Post mostCommented = null;
        for (Post post : DataStore.getInstance().getPosts().values()) {
            if (mostCommented == null
                    || post.getComments().size() > mostCommented.getComments().size()
                    || (post.getComments().size() == mostCommented.getComments().size()
                    && post.getPostId() < mostCommented.getPostId())) {
                mostCommented = post;
            }
        }
        System.out.println("Q3 - Post with the most comments: "
                + (mostCommented == null ? "No post found" : mostCommented.getPostId()));
    }

    // Q4: Five users with the fewest posts, including users with no posts.
    public void getLeastActiveUsersByPosts() {
        Map<Integer, Integer> postCounts = new HashMap<Integer, Integer>();
        for (Post post : DataStore.getInstance().getPosts().values()) {
            int userId = post.getUserId();
            postCounts.put(userId, countFor(postCounts, userId) + 1);
        }
        printLowestUsers("Q4 - Five least-active users by posts:", postCounts, "posts");
    }

    // Q5: Five users with the fewest comments they authored.
    public void getLeastActiveUsersByComments() {
        Map<Integer, Integer> commentCounts = new HashMap<Integer, Integer>();
        for (Comment comment : DataStore.getInstance().getComments().values()) {
            int userId = comment.getUserId();
            commentCounts.put(userId, countFor(commentCounts, userId) + 1);
        }
        printLowestUsers("Q5 - Five least-active users by comments:", commentCounts, "comments");
    }

    // Q6 and Q7: Total activity = posts + authored comments + likes on those comments.
    public void getLeastAndMostActiveUsersOverall() {
        Map<Integer, Integer> totals = new HashMap<Integer, Integer>();
        for (Comment comment : DataStore.getInstance().getComments().values()) {
            int userId = comment.getUserId();
            totals.put(userId, countFor(totals, userId) + 1 + comment.getLikes());
        }
        for (Post post : DataStore.getInstance().getPosts().values()) {
            int userId = post.getUserId();
            totals.put(userId, countFor(totals, userId) + 1);
        }

        ArrayList<User> users = sortedUsers(totals);
        System.out.println("Q6 - Five least-active users overall:");
        for (int i = 0; i < Math.min(5, users.size()); i++) {
            printUser(users.get(i), totals, "total activity");
        }

        System.out.println("Q7 - Five most-active users overall:");
        for (int i = users.size() - 1; i >= Math.max(0, users.size() - 5); i--) {
            printUser(users.get(i), totals, "total activity");
        }
    }

    private int countFor(Map<Integer, Integer> counts, int userId) {
        return counts.containsKey(userId) ? counts.get(userId) : 0;
    }

    private ArrayList<User> sortedUsers(Map<Integer, Integer> counts) {
        ArrayList<User> users = new ArrayList<User>(DataStore.getInstance().getUsers().values());
        Collections.sort(users, new UserMapComparator(counts));
        return users;
    }

    private void printLowestUsers(String heading, Map<Integer, Integer> counts, String label) {
        System.out.println(heading);
        ArrayList<User> users = sortedUsers(counts);
        for (int i = 0; i < Math.min(5, users.size()); i++) {
            printUser(users.get(i), counts, label);
        }
    }

    private void printUser(User user, Map<Integer, Integer> counts, String label) {
        System.out.println("  " + user + " - " + label + ": " + countFor(counts, user.getId()));
    }
}
