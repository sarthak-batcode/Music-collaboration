<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.musiccollab.model.*" %>
<%@ page import="com.musiccollab.util.HtmlUtil" %>
<%!
    // short helper so every printed value is HTML-escaped
    private static String esc(Object value) { return HtmlUtil.esc(value); }
%>
<%
    User me = (User) request.getAttribute("me");
    List<Project> owned = (List<Project>) request.getAttribute("ownedProjects");
    List<Project> joined = (List<Project>) request.getAttribute("joinedProjects");
    List<MusicFile> myFiles = (List<MusicFile>) request.getAttribute("myFiles");
    String msg = request.getParameter("msg");
    String err = request.getParameter("err");
    String ctx = request.getContextPath();

    String initial = (me.getName() == null || me.getName().isBlank())
            ? "?" : me.getName().trim().substring(0, 1).toUpperCase();
    String memberSince = (me.getCreatedAt() == null)
            ? "-" : new java.text.SimpleDateFormat("dd MMM yyyy").format(me.getCreatedAt());
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Space - MusicCollab</title>
    <style>
        body { margin: 0; font-family: Arial, sans-serif; background: #101124; color: white; }
        header { padding: 18px 28px; background: #191a35; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; }
        header h1 { color: #b9a0ff; margin: 0; font-size: 22px; }
        header a { color: #b9a0ff; text-decoration: none; }
        header a.active { color: white; border-bottom: 2px solid #9270ff; padding-bottom: 3px; }
        .wrap { padding: 24px; max-width: 1100px; margin: auto; }
        .msg { background: #1c3a2a; color: #9fffc4; padding: 12px; border-radius: 8px; margin-bottom: 20px; }
        .err { background: #3a1b2d; color: #ff9fb5; padding: 12px; border-radius: 8px; margin-bottom: 20px; }
        section { background: #191a35; border-radius: 14px; padding: 22px; margin-bottom: 26px; }
        h2 { color: #b9a0ff; margin-top: 0; }
        h3 { color: #d0d0df; margin-bottom: 8px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 9px 10px; text-align: left; border-bottom: 1px solid #2c2d4d; }
        th { color: #b9a0ff; }
        input, button {
            box-sizing: border-box; padding: 8px; border-radius: 6px;
            border: 1px solid #454566; background: #101124; color: white; font-size: 14px;
        }
        button { background: #9270ff; border: none; cursor: pointer; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; }
        label { font-size: 13px; color: #d0d0df; display: block; margin-bottom: 4px; }
        .muted { color: #8a8aa5; font-size: 12px; }
        .badge { padding: 3px 8px; border-radius: 10px; font-size: 12px; }
        .b-PENDING { background: #4d4420; color: #ffe08a; }
        .b-APPROVED { background: #1c3a2a; color: #9fffc4; }
        .b-REJECTED { background: #3a1b2d; color: #ff9fb5; }
        .b-ACTIVE { background: #1c3a2a; color: #9fffc4; }
        .b-COMPLETED { background: #20304d; color: #9fc8ff; }
        .b-ON_HOLD { background: #4d4420; color: #ffe08a; }
        .b-ADMIN { background: #3a1b2d; color: #ff9fb5; }
        .b-MUSICIAN { background: #2b2350; color: #cbb8ff; }

        .profile { display: flex; align-items: center; gap: 20px; flex-wrap: wrap; }
        .avatar { width: 76px; height: 76px; border-radius: 50%; background: linear-gradient(135deg, #9270ff, #4f7bff);
                  display: flex; align-items: center; justify-content: center; font-size: 32px; font-weight: bold; }
        .profile h2 { margin: 0 0 4px; color: white; }
        .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; margin-top: 20px; }
        .stat { background: #101124; border-radius: 10px; padding: 14px; text-align: center; }
        .stat b { display: block; font-size: 26px; color: #b9a0ff; }
        .cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 14px; }
        .card { background: #101124; border: 1px solid #2c2d4d; border-radius: 12px; padding: 16px; }
        .card h3 { margin: 0 0 6px; color: white; }
        .card p { margin: 6px 0; font-size: 13px; color: #d0d0df; }
        .info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 26px; }
    </style>
</head>
<body>
<header>
    <h1>MusicCollab &middot; My Space</h1>
    <div>
        <a href="<%= ctx %>/musician/dashboard">Dashboard</a> &nbsp;|&nbsp;
        <a class="active" href="<%= ctx %>/musician/my-space">My Space</a> &nbsp;|&nbsp;
        <a href="<%= ctx %>/logout">Logout</a>
    </div>
</header>

<div class="wrap">

    <% if (msg != null && !msg.isBlank()) { %><div class="msg"><%= esc(msg) %></div><% } %>
    <% if (err != null && !err.isBlank()) { %><div class="err"><%= esc(err) %></div><% } %>

    <!-- ================= PROFILE SUMMARY ================= -->
    <section>
        <div class="profile">
            <div class="avatar"><%= esc(initial) %></div>
            <div>
                <h2><%= esc(me.getName()) %></h2>
                <div class="muted"><%= esc(me.getEmail()) %></div>
                <div style="margin-top:8px;">
                    <span class="badge b-<%= esc(me.getRole()) %>"><%= esc(me.getRole()) %></span>
                    <span class="muted">&nbsp;Member since <%= memberSince %></span>
                </div>
            </div>
        </div>
        <div class="stats">
            <div class="stat"><b><%= owned.size() %></b>Projects I own</div>
            <div class="stat"><b><%= joined.size() %></b>Collaborations</div>
            <div class="stat"><b><%= myFiles.size() %></b>Files I uploaded</div>
        </div>
    </section>

    <!-- ================= MUSIC I'M WORKING ON ================= -->
    <section>
        <h2>Music I'm Working On</h2>
        <h3>My projects</h3>
        <% if (owned.isEmpty()) { %>
            <p class="muted">You have not started a project yet. Create one from your
                <a style="color:#b9a0ff" href="<%= ctx %>/musician/dashboard">dashboard</a>.</p>
        <% } else { %>
        <div class="cards">
            <% for (Project p : owned) { %>
            <div class="card">
                <h3><%= esc(p.getTitle()) %></h3>
                <span class="badge b-<%= esc(p.getStatus()) %>"><%= esc(p.getStatus()) %></span>
                <p><%= esc(p.getDescription()) %></p>
                <p class="muted">Deadline: <%= p.getDeadline() == null ? "-" : p.getDeadline() %></p>
                <p class="muted">Team: <%= esc(p.getCollaborators()) %></p>
            </div>
            <% } %>
        </div>
        <% } %>

        <h3 style="margin-top:24px;">Tracks I uploaded</h3>
        <% if (myFiles.isEmpty()) { %>
            <p class="muted">You have not uploaded any music files yet.</p>
        <% } else { %>
        <table>
            <tr><th>File</th><th>Project</th><th>Status</th><th>Notes</th><th>Uploaded</th></tr>
            <% for (MusicFile f : myFiles) { %>
            <tr>
                <td>
                    <% if ("APPROVED".equals(f.getStatus())) { %>
                        <a style="color:#b9a0ff" href="<%= ctx + "/" + esc(f.getFilePath()) %>"><%= esc(f.getFileName()) %></a>
                    <% } else { %>
                        <%= esc(f.getFileName()) %>
                    <% } %>
                </td>
                <td><%= esc(f.getProjectTitle()) %></td>
                <td><span class="badge b-<%= esc(f.getStatus()) %>"><%= esc(f.getStatus()) %></span></td>
                <td><%= esc(f.getComments()) %></td>
                <td><%= f.getUploadedAt() == null ? "-" : new java.text.SimpleDateFormat("dd MMM yyyy").format(f.getUploadedAt()) %></td>
            </tr>
            <% } %>
        </table>
        <% } %>
    </section>

    <!-- ================= MUSIC I COLLABORATED ON ================= -->
    <section>
        <h2>Music I Collaborated On</h2>
        <% if (joined.isEmpty()) { %>
            <p class="muted">You have not been added to anyone else's project yet.</p>
        <% } else { %>
        <table>
            <tr><th>Project</th><th>Owner</th><th>Team</th><th>Deadline</th><th>Status</th></tr>
            <% for (Project p : joined) { %>
            <tr>
                <td><b><%= esc(p.getTitle()) %></b><br><span class="muted"><%= esc(p.getDescription()) %></span></td>
                <td><%= esc(p.getOwnerName()) %></td>
                <td><%= esc(p.getCollaborators()) %></td>
                <td><%= p.getDeadline() == null ? "-" : p.getDeadline() %></td>
                <td><span class="badge b-<%= esc(p.getStatus()) %>"><%= esc(p.getStatus()) %></span></td>
            </tr>
            <% } %>
        </table>
        <% } %>
    </section>

    <!-- ================= PERSONAL INFO ================= -->
    <section>
        <h2>My Personal Info</h2>
        <div class="info-grid">

            <form action="<%= ctx %>/musician/my-space" method="post">
                <h3>Account details</h3>
                <input type="hidden" name="action" value="updateProfile">
                <div style="margin-bottom:12px;">
                    <label>Full name</label>
                    <input type="text" name="name" value="<%= esc(me.getName()) %>" maxlength="100" required style="width:100%">
                </div>
                <div style="margin-bottom:12px;">
                    <label>Email</label>
                    <input type="email" name="email" value="<%= esc(me.getEmail()) %>" maxlength="150" required style="width:100%">
                </div>
                <div style="margin-bottom:12px;">
                    <label>Role</label>
                    <input type="text" value="<%= esc(me.getRole()) %>" disabled style="width:100%">
                </div>
                <button type="submit">Save Changes</button>
            </form>

            <form action="<%= ctx %>/musician/my-space" method="post">
                <h3>Change password</h3>
                <input type="hidden" name="action" value="changePassword">
                <div style="margin-bottom:12px;">
                    <label>Current password</label>
                    <input type="password" name="currentPassword" required style="width:100%" autocomplete="current-password">
                </div>
                <div style="margin-bottom:12px;">
                    <label>New password (min 6 characters)</label>
                    <input type="password" name="newPassword" minlength="6" required style="width:100%" autocomplete="new-password">
                </div>
                <div style="margin-bottom:12px;">
                    <label>Confirm new password</label>
                    <input type="password" name="confirmPassword" minlength="6" required style="width:100%" autocomplete="new-password">
                </div>
                <button type="submit">Update Password</button>
            </form>

        </div>
    </section>

</div>
</body>
</html>
