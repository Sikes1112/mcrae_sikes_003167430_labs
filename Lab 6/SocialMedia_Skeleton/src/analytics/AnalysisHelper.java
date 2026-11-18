package analytics;

import data.DataStore;
import java.util.Map;
import model.Comment;
import model.Post;

/** Answers the core social-media analytics questions using the starter data model. */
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
}
