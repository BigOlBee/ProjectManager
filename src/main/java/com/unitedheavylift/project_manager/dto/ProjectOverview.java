package com.unitedheavylift.project_manager.dto;

/**
 * One row of the project list on the default starting page.
 *
 * @param id            project ID (for the link to the project page)
 * @param title         project title
 * @param projectStatus project status, e.g. "in_progress"
 * @param customerName  name of the customer
 * @param memberRole    the current user's role in the project
 *                      ("lead", "contributor", "guest");
 *                      {@code null} if the user is not a member (admins)
 */
public record ProjectOverview(Integer id,
                              String title,
                              String projectStatus,
                              String customerName,
                              String memberRole) {
}


