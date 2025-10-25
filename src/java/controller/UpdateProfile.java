/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Yohan Silva
 */
@WebServlet(name = "UpdateProfile", urlPatterns = {"/UpdateProfile"})
@MultipartConfig
public class UpdateProfile extends HttpServlet {

    private static final String UPLOAD_PATH = "profile-image";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String selectedCity = request.getParameter("city");

        Part filePart = request.getPart("profileImage");

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        try {
            Criteria c= s.createCriteria(User.class);
            c.add(Restrictions.eq("email", email));
            User user = (User)c.uniqueResult();

            if (user == null) {
                responseObject.addProperty("message", "User not found!");
            } else if (fullName.isEmpty()) {
                responseObject.addProperty("message", "Full Name is Required");
            } else if (username.isEmpty()) {
                responseObject.addProperty("message", "Username is Required");
            } else if (!Util.isEmailValid(email)) {
                responseObject.addProperty("message", "Enter Valid Email Address");
            } else if (Integer.parseInt(selectedCity) == 0) {
                responseObject.addProperty("message", "Select a Valid City");
            } else {
                user.setName(fullName);
                user.setUsername(username);

                City city = (City) s.get(City.class, Integer.valueOf(selectedCity));
                user.setCity(city);

                if (filePart != null && filePart.getSize() > 0) {
                    String appPath = getServletContext().getRealPath("");
                    String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + UPLOAD_PATH);
                    File uploadDir = new File(newPath);
                    if (!uploadDir.exists()) {
                        uploadDir.mkdir();
                    }

                    String fileName = System.currentTimeMillis() + "_profile.png";
                    File profile = new File(uploadDir, fileName);
                    Files.copy(filePart.getInputStream(), profile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    user.setProfileImagePath(fileName);
                }

                // Save changes
                s.update(user);
                tx.commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Profile updated successfully!");
            }
        } catch (Exception e) {
            tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("message", "Error updating profile: " + e.getMessage());
        } finally {
            s.close();
        }

        Gson gson = new Gson();
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);

    }

}
