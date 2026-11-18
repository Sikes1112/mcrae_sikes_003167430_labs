# INFO 5100 — Lab 6: Social Media Analytics

This folder contains the professor's NetBeans/Ant Java starter project with the seven requested analytics implemented. The recording labels the exercise "Lab 5," but the submission instructions specify **Lab 6**.

## Run

1. In NetBeans, open the project at `Lab 6/SocialMedia_Skeleton`.
2. Run `main.SocialMedia_Main` (or **Run Project**). Results for Q1–Q7 print in the Output window.
3. Alternatively, from the project folder run `ant clean jar`, followed by `java -jar dist/SocialMedia_Skeleton.jar`.

**Note:** The instructor's `DataGenerator` creates new random `CommentData.csv` and `UserCatalogue.csv` files in the working directory every run, so numeric results change. The original supplied sample CSVs are included here. Run the JAR from a temporary directory if you want to preserve them.

## Scope and interpretation

- Q1: Mean likes per comment (fractional average, and `0.0` if no comments).
- Q2: Post containing the **single comment with the most likes**, as explained in the recording.
- Q3: Post with the greatest number of comments.
- Q4/Q5: Five users with the fewest authored posts or comments; users with no activity count as zero.
- Q6/Q7: Five least/most active users, scored by **authored posts + authored comments + likes on those authored comments**.
- Ties are resolved by ID for repeatability; fewer than five users means showing those available.

Changes are restricted to `src/analytics/AnalysisHelper.java`, new `src/analytics/UserMapComparator.java`, `src/main/SocialMedia_Main.java`, and `nbproject/project.properties` (Java 8 compilation compatibility). The existing model, data handling, and NetBeans/Ant project structure are unchanged.

## Submission requirement

Commit and push this **Lab 6** folder to the Labs GitHub repository. Upload a **real screenshot of the GitHub repository page** displaying the pushed folder/files. The screenshot is a separate required deliverable; this project ZIP is not that screenshot.
