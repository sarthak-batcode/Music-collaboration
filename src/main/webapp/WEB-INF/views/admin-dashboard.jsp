<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.musiccollab.model.*" %>
<%
    User admin = (User) session.getAttribute("user");
    List<User> users = (List<User>) request.getAttribute("users");
    List<MusicFile> pendingFiles = (List<MusicFile>) request.getAttribute("pendingFiles");
    Map<String, String> settings = (Map<String, String>) request.getAttribute("settings");
    List<Activity> activities = (List<Activity>) request.getAttribute("activities");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - MusicCollab</title>
    <style>
        body { margin: 0; font-family: Arial, sans-serif; background: #101124; color: white; }
        header { padding: 18px 28px; background: #191a35; display: flex; justify-content: space-between; align-items: center; }
        header h1 { color: #b9a0ff; margin: 0; font-size: 22px; }
        header a { color: #b9a0ff; text-decoration: none; }
        .wrap { padding: 24px; max-width: 1100px; margin: auto; }
        .msg { background: #1c3a2a; color: #9fffc4; padding: 12px; border-radius: 8px; margin-bottom: 20px; }
        section { background: #191a35; border-radius: 14px; padding: 22px; margin-bottom: 26px; }
        h2 { color: #b9a0ff; margin-top: 0; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 9px 10px; text-align: left; border-bottom: 1px solid #2c2d4d; }
        th { color: #b9a0ff; }
        input, select, button, textarea {
            box-sizing: border-box; padding: 8px; border-radius: 6px;
            border: 1px solid #454566; background: #101124; color: white; font-size: 14px;
        }
        button { background: #9270ff; border: none; cursor: pointer; }
        button.danger { background: #d65a7d; }
        button.ok { background: #3fa672; }
        form.inline { display: inline; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 12px; }
        label { font-size: 13px; color: #d0d0df; display: block; margin-bottom: 4px; }
        ul.activity { list-style: none; padding: 0; margin: 0; font-size: 14px; }
        ul.activity li { padding: 7px 0; border-bottom: 1px solid #2c2d4d; color: #d0d0df; }
        .muted { color: #8a8aa5; font-size: 12px; }
    </style>
</head>
<body>
<header>
    <h1>MusicCollab &middot; Admin Dashboard</h1>
    <div>Hello, <%= admin.getName() %> &nbsp;|&nbsp; <a href="<%= request.getContextPath() %>/logout">Logout</a></div>
</header>

<div class="wrap">

    <% if (msg != null && !msg.isBlank()) { %>
        <div class="msg"><%= msg %></div>
    <% } %>

    <!-- ================= USER MANAGEMENT ================= -->
    <section>
        <h2>User Management</h2>

        <table>
            <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Actions</th></tr>
            <% for (User u : users) { %>
            <tr>
                <td><%= u.getId() %></td>
                <td><input form="uform<%= u.getId() %>" type="text" name="name" value="<%= u.getName() %>" required></td>
                <td><input form="uform<%= u.getId() %>" type="email" name="email" value="<%= u.getEmail() %>" required></td>
                <td>
                    <select form="uform<%= u.getId() %>" name="role">
                        <option value="MUSICIAN" <%= "MUSICIAN".equals(u.getRole()) ? "selected" : "" %>>MUSICIAN</option>
                        <option value="ADMIN" <%= "ADMIN".equals(u.getRole()) ? "selected" : "" %>>ADMIN</option>
                    </select>
                </td>
                <td>
                    <form class="inline" id="uform<%= u.getId() %>"
                          action="<%= request.getContextPath() %>/admin/users" method="post">
                        <input type="hidden" name="id" value="<%= u.getId() %>">
                        <button type="submit" name="action" value="update">Save</button>
                        <% if (u.getId() != admin.getId()) { %>
                            <button class="danger" type="submit" name="action" value="delete"
                                    onclick="return confirm('Delete this user?');">Delete</button>
                        <% } %>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>

        <h3 style="color:#d0d0df;">Create New User</h3>
        <form action="<%= request.getContextPath() %>/admin/users" method="post" class="grid">
            <div><label>Name</label><input type="text" name="name" required style="width:100%"></div>
            <div><label>Email</label><input type="email" name="email" required style="width:100%"></div>
            <div><label>Password</label><input type="password" name="password" required style="width:100%"></div>
            <div><label>Role</label>
                <select name="role" style="width:100%">
                    <option value="MUSICIAN">MUSICIAN</option>
                    <option value="ADMIN">ADMIN</option>
                </select>
            </div>
            <div style="align-self:end;">
                <button type="submit" name="action" value="create" style="width:100%">Create User</button>
            </div>
        </form>
    </section>

    <!-- ================= CONTENT MODERATION ================= -->
    <section>
        <h2>Content Moderation</h2>
        <% if (pendingFiles.isEmpty()) { %>
            <p class="muted">No content is waiting for approval.</p>
        <% } else { %>
        <table>
            <tr><th>ID</th><th>File</th><th>Project</th><th>Uploaded by</th><th>Notes</th><th>Decision</th></tr>
            <% for (MusicFile f : pendingFiles) { %>
            <tr>
                <td><%= f.getId() %></td>
                <td><%= f.getFileName() %></td>
                <td><%= f.getProjectTitle() %></td>
                <td><%= f.getUploaderName() %></td>
                <td><%= f.getComments() == null ? "" : f.getComments() %></td>
                <td>
                    <form class="inline" action="<%= request.getContextPath() %>/admin/moderation" method="post">
                        <input type="hidden" name="fileId" value="<%= f.getId() %>">
                        <button class="ok" type="submit" name="decision" value="APPROVED">Approve</button>
                        <button class="danger" type="submit" name="decision" value="REJECTED">Reject</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
        <% } %>
    </section>

    <!-- ================= SYSTEM SETTINGS ================= -->
    <section>
        <h2>System Settings</h2>
        <form action="<%= request.getContextPath() %>/admin/settings" method="post" class="grid">
            <div>
                <label>Platform name</label>
                <input type="text" name="platform_name" style="width:100%"
                       value="<%= settings.getOrDefault("platform_name", "MusicCollab") %>">
            </div>
            <div>
                <label>Registration open</label>
                <select name="registration_open" style="width:100%">
                    <option value="true"  <%= "true".equals(settings.getOrDefault("registration_open", "true")) ? "selected" : "" %>>Yes</option>
                    <option value="false" <%= "false".equals(settings.getOrDefault("registration_open", "true")) ? "selected" : "" %>>No</option>
                </select>
            </div>
            <div>
                <label>Max upload size (MB)</label>
                <input type="number" name="max_upload_mb" min="1" max="50" style="width:100%"
                       value="<%= settings.getOrDefault("max_upload_mb", "25") %>">
            </div>
            <div>
                <label>Auto-approve uploads</label>
                <select name="auto_approve_uploads" style="width:100%">
                    <option value="false" <%= "false".equals(settings.getOrDefault("auto_approve_uploads", "false")) ? "selected" : "" %>>No</option>
                    <option value="true"  <%= "true".equals(settings.getOrDefault("auto_approve_uploads", "false")) ? "selected" : "" %>>Yes</option>
                </select>
            </div>
            <div style="align-self:end;">
                <button type="submit" style="width:100%">Save Settings</button>
            </div>
        </form>
    </section>

    <!-- ================= ACTIVITY MONITORING ================= -->
    <section>
        <h2>Activity Monitoring</h2>
        <% if (activities.isEmpty()) { %>
            <p class="muted">No activity yet.</p>
        <% } else { %>
        <ul class="activity">
            <% for (Activity a : activities) { %>
                <li><%= a.getMessage() %> <span class="muted">&mdash; <%= a.getCreatedAt() %></span></li>
            <% } %>
        </ul>
        <% } %>
    </section>

</div>
</body>
</html>
