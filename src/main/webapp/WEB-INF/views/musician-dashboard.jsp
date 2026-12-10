<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.musiccollab.model.*" %>
<%
    User me = (User) session.getAttribute("user");
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    List<MusicFile> files = (List<MusicFile>) request.getAttribute("files");
    List<PortfolioItem> portfolio = (List<PortfolioItem>) request.getAttribute("portfolio");
    List<Activity> notifications = (List<Activity>) request.getAttribute("notifications");
    List<User> musicians = (List<User>) request.getAttribute("musicians");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Musician Dashboard - MusicCollab</title>
    <style>
        body { margin: 0; font-family: Arial, sans-serif; background: #101124; color: white; }
        header { padding: 18px 28px; background: #191a35; display: flex; justify-content: space-between; align-items: center; }
        header h1 { color: #b9a0ff; margin: 0; font-size: 22px; }
        header a { color: #b9a0ff; text-decoration: none; }
        .wrap { padding: 24px; max-width: 1100px; margin: auto; }
        .msg { background: #1c3a2a; color: #9fffc4; padding: 12px; border-radius: 8px; margin-bottom: 20px; }
        section { background: #191a35; border-radius: 14px; padding: 22px; margin-bottom: 26px; }
        h2 { color: #b9a0ff; margin-top: 0; }
        h3 { color: #d0d0df; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 9px 10px; text-align: left; border-bottom: 1px solid #2c2d4d; }
        th { color: #b9a0ff; }
        input, select, button, textarea {
            box-sizing: border-box; padding: 8px; border-radius: 6px;
            border: 1px solid #454566; background: #101124; color: white; font-size: 14px;
        }
        button { background: #9270ff; border: none; cursor: pointer; }
        button.danger { background: #d65a7d; }
        form.inline { display: inline; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 12px; }
        label { font-size: 13px; color: #d0d0df; display: block; margin-bottom: 4px; }
        ul.activity { list-style: none; padding: 0; margin: 0; font-size: 14px; }
        ul.activity li { padding: 7px 0; border-bottom: 1px solid #2c2d4d; color: #d0d0df; }
        .muted { color: #8a8aa5; font-size: 12px; }
        .badge { padding: 3px 8px; border-radius: 10px; font-size: 12px; }
        .b-PENDING { background: #4d4420; color: #ffe08a; }
        .b-APPROVED { background: #1c3a2a; color: #9fffc4; }
        .b-REJECTED { background: #3a1b2d; color: #ff9fb5; }
        .b-ACTIVE { background: #1c3a2a; color: #9fffc4; }
        .b-COMPLETED { background: #20304d; color: #9fc8ff; }
        .b-ON_HOLD { background: #4d4420; color: #ffe08a; }
    </style>
</head>
<body>
<header>
    <h1>MusicCollab &middot; Musician Dashboard</h1>
    <div>Hello, <%= me.getName() %> &nbsp;|&nbsp; <a href="<%= request.getContextPath() %>/musician/my-space">My Space</a> &nbsp;|&nbsp; <a href="<%= request.getContextPath() %>/logout">Logout</a></div>
</header>

<div class="wrap">

    <% if (msg != null && !msg.isBlank()) { %>
        <div class="msg"><%= msg %></div>
    <% } %>

    <!-- ================= PROJECT COLLABORATION ================= -->
    <section>
        <h2>Project Collaboration</h2>

        <% if (projects.isEmpty()) { %>
            <p class="muted">You have no projects yet. Create your first one below.</p>
        <% } else { %>
        <table>
            <tr><th>Title</th><th>Description</th><th>Owner</th><th>Collaborators</th><th>Deadline</th><th>Status</th><th>Update</th></tr>
            <% for (Project p : projects) { %>
            <tr>
                <td><%= p.getTitle() %></td>
                <td><%= p.getDescription() == null ? "" : p.getDescription() %></td>
                <td><%= p.getOwnerName() %></td>
                <td><%= p.getCollaborators() == null ? "" : p.getCollaborators() %></td>
                <td><%= p.getDeadline() == null ? "-" : p.getDeadline() %></td>
                <td><span class="badge b-<%= p.getStatus() %>"><%= p.getStatus() %></span></td>
                <td>
                    <form class="inline" action="<%= request.getContextPath() %>/musician/projects" method="post">
                        <input type="hidden" name="action" value="updateStatus">
                        <input type="hidden" name="projectId" value="<%= p.getId() %>">
                        <select name="status">
                            <option value="ACTIVE">ACTIVE</option>
                            <option value="ON_HOLD">ON_HOLD</option>
                            <option value="COMPLETED">COMPLETED</option>
                        </select>
                        <button type="submit">Set</button>
                    </form>
                    <form class="inline" action="<%= request.getContextPath() %>/musician/projects" method="post">
                        <input type="hidden" name="action" value="addCollaborator">
                        <input type="hidden" name="projectId" value="<%= p.getId() %>">
                        <select name="collaboratorId">
                            <% for (User m : musicians) { %>
                                <option value="<%= m.getId() %>"><%= m.getName() %></option>
                            <% } %>
                        </select>
                        <button type="submit">Add Collaborator</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
        <% } %>

        <h3>Create New Project</h3>
        <form action="<%= request.getContextPath() %>/musician/projects" method="post" class="grid">
            <input type="hidden" name="action" value="create">
            <div><label>Title</label><input type="text" name="title" required style="width:100%"></div>
            <div><label>Description</label><input type="text" name="description" style="width:100%"></div>
            <div><label>Deadline</label><input type="date" name="deadline" style="width:100%"></div>
            <div style="align-self:end;"><button type="submit" style="width:100%">Create Project</button></div>
        </form>
    </section>

    <!-- ================= MUSIC FILE MANAGEMENT ================= -->
    <section>
        <h2>Music File Management</h2>

        <% if (files.isEmpty()) { %>
            <p class="muted">No files shared on your projects yet.</p>
        <% } else { %>
        <table>
            <tr><th>File</th><th>Project</th><th>Shared by</th><th>Status</th><th>Notes</th><th>Edit Notes</th></tr>
            <% for (MusicFile f : files) { %>
            <tr>
                <td>
                    <% if ("APPROVED".equals(f.getStatus())) { %>
                        <a style="color:#b9a0ff" href="<%= request.getContextPath() + "/" + f.getFilePath() %>"><%= f.getFileName() %></a>
                    <% } else { %>
                        <%= f.getFileName() %>
                    <% } %>
                </td>
                <td><%= f.getProjectTitle() %></td>
                <td><%= f.getUploaderName() %></td>
                <td><span class="badge b-<%= f.getStatus() %>"><%= f.getStatus() %></span></td>
                <td><%= f.getComments() == null ? "" : f.getComments() %></td>
                <td>
                    <form class="inline" action="<%= request.getContextPath() %>/musician/files" method="post">
                        <input type="hidden" name="action" value="editComments">
                        <input type="hidden" name="fileId" value="<%= f.getId() %>">
                        <input type="text" name="comments" placeholder="New note..." required>
                        <button type="submit">Save</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
        <% } %>

        <h3>Share a Music File</h3>
        <form action="<%= request.getContextPath() %>/musician/files" method="post"
              enctype="multipart/form-data" class="grid">
            <input type="hidden" name="action" value="upload">
            <div>
                <label>Project</label>
                <select name="projectId" required style="width:100%">
                    <% for (Project p : projects) { %>
                        <option value="<%= p.getId() %>"><%= p.getTitle() %></option>
                    <% } %>
                </select>
            </div>
            <div><label>Audio file</label><input type="file" name="musicFile" accept="audio/*" required style="width:100%"></div>
            <div><label>Notes / comments</label><input type="text" name="comments" style="width:100%"></div>
            <div style="align-self:end;"><button type="submit" style="width:100%">Upload &amp; Share</button></div>
        </form>
    </section>

    <!-- ================= MUSIC PORTFOLIO ================= -->
    <section>
        <h2>My Music Portfolio</h2>

        <% if (portfolio.isEmpty()) { %>
            <p class="muted">Your portfolio is empty. Add your first song or album below.</p>
        <% } else { %>
        <table>
            <tr><th>Type</th><th>Title</th><th>Genre</th><th>Year</th><th>Description</th><th>Actions</th></tr>
            <% for (PortfolioItem item : portfolio) { %>
            <tr>
                <td>
                    <select form="pform<%= item.getId() %>" name="type">
                        <option value="SONG" <%= "SONG".equals(item.getType()) ? "selected" : "" %>>SONG</option>
                        <option value="ALBUM" <%= "ALBUM".equals(item.getType()) ? "selected" : "" %>>ALBUM</option>
                    </select>
                </td>
                <td><input form="pform<%= item.getId() %>" type="text" name="title" value="<%= item.getTitle() %>" required></td>
                <td><input form="pform<%= item.getId() %>" type="text" name="genre" value="<%= item.getGenre() == null ? "" : item.getGenre() %>"></td>
                <td><input form="pform<%= item.getId() %>" type="number" name="releaseYear" value="<%= item.getReleaseYear() %>" style="width:80px"></td>
                <td><input form="pform<%= item.getId() %>" type="text" name="description" value="<%= item.getDescription() == null ? "" : item.getDescription() %>"></td>
                <td>
                    <form class="inline" id="pform<%= item.getId() %>"
                          action="<%= request.getContextPath() %>/musician/portfolio" method="post">
                        <input type="hidden" name="id" value="<%= item.getId() %>">
                        <button type="submit" name="action" value="update">Save</button>
                        <button class="danger" type="submit" name="action" value="delete"
                                onclick="return confirm('Remove this item?');">Delete</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
        <% } %>

        <h3>Add Song / Album</h3>
        <form action="<%= request.getContextPath() %>/musician/portfolio" method="post" class="grid">
            <input type="hidden" name="action" value="add">
            <div>
                <label>Type</label>
                <select name="type" style="width:100%">
                    <option value="SONG">SONG</option>
                    <option value="ALBUM">ALBUM</option>
                </select>
            </div>
            <div><label>Title</label><input type="text" name="title" required style="width:100%"></div>
            <div><label>Genre</label><input type="text" name="genre" style="width:100%"></div>
            <div><label>Release year</label><input type="number" name="releaseYear" style="width:100%"></div>
            <div><label>Description</label><input type="text" name="description" style="width:100%"></div>
            <div style="align-self:end;"><button type="submit" style="width:100%">Add to Portfolio</button></div>
        </form>
    </section>

    <!-- ================= NOTIFICATION CENTER ================= -->
    <section>
        <h2>Notification Center</h2>
        <% if (notifications.isEmpty()) { %>
            <p class="muted">No notifications yet.</p>
        <% } else { %>
        <ul class="activity">
            <% for (Activity a : notifications) { %>
                <li><%= a.getMessage() %> <span class="muted">&mdash; <%= a.getCreatedAt() %></span></li>
            <% } %>
        </ul>
        <% } %>
    </section>

</div>
</body>
</html>
