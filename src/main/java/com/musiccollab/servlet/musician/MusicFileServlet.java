package com.musiccollab.servlet.musician;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.MusicFileDAO;
import com.musiccollab.dao.SettingsDAO;
import com.musiccollab.model.MusicFile;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Musician - Share and Edit Music Files.
 * Input:  music file details (file upload, edits, comments)
 * Output: confirmation message for successful file sharing / editing
 */
@WebServlet("/musician/files")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,       // 1 MB in memory
        maxFileSize = 1024L * 1024 * 50,       // 50 MB per file
        maxRequestSize = 1024L * 1024 * 60     // 60 MB per request
)
public class MusicFileServlet extends HttpServlet {

    private final MusicFileDAO musicFileDAO = new MusicFileDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        String msg;

        if ("upload".equals(action)) {
            msg = handleUpload(request, user);
        } else if ("editComments".equals(action)) {
            int fileId = Integer.parseInt(request.getParameter("fileId"));
            String comments = request.getParameter("comments");
            boolean ok = musicFileDAO.updateComments(fileId, comments);
            msg = ok ? "File notes updated successfully."
                     : "Could not update file notes.";
            if (ok) activityDAO.log(user.getId(),
                    user.getName() + " edited notes on file #" + fileId);
        } else {
            msg = "Unknown action.";
        }

        response.sendRedirect(request.getContextPath()
                + "/musician/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }

    private String handleUpload(HttpServletRequest request, User user)
            throws ServletException, IOException {

        int projectId = Integer.parseInt(request.getParameter("projectId"));
        String comments = request.getParameter("comments");
        Part filePart = request.getPart("musicFile");

        if (filePart == null || filePart.getSize() == 0) {
            return "Please choose a music file to upload.";
        }

        String submitted = Paths.get(filePart.getSubmittedFileName())
                .getFileName().toString();

        // only allow common audio formats
        String lower = submitted.toLowerCase();
        if (!(lower.endsWith(".mp3") || lower.endsWith(".wav")
                || lower.endsWith(".ogg") || lower.endsWith(".flac")
                || lower.endsWith(".m4a") || lower.endsWith(".mid"))) {
            return "Only audio files are allowed (mp3, wav, ogg, flac, m4a, mid).";
        }

        // save to <webapp>/uploads with a unique name
        String uploadDir = getServletContext().getRealPath("/uploads");
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String storedName = UUID.randomUUID() + "_" + submitted;
        filePart.write(uploadDir + File.separator + storedName);

        MusicFile f = new MusicFile();
        f.setProjectId(projectId);
        f.setUploaderId(user.getId());
        f.setFileName(submitted);
        f.setFilePath("uploads/" + storedName);
        f.setComments(comments);

        boolean ok = musicFileDAO.saveFile(f);

        if (ok) {
            // if the admin enabled auto-approval, approve immediately
            if ("true".equals(settingsDAO.getSetting("auto_approve_uploads", "false"))) {
                // newest file for this uploader was just inserted; simple approach:
                // approve all this uploader's pending copies of this exact stored path
                // (unique UUID name means exactly one row matches)
                approveByPath(f.getFilePath());
            }
            activityDAO.log(user.getId(),
                    user.getName() + " shared file \"" + submitted + "\" on project #" + projectId);
            return "File shared successfully. It is now waiting for admin approval.";
        }
        return "Could not save the file details.";
    }

    private void approveByPath(String filePath) {
        try (java.sql.Connection con = com.musiccollab.util.DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(
                     "UPDATE music_files SET status = 'APPROVED' WHERE file_path = ?")) {
            ps.setString(1, filePath);
            ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }
}
