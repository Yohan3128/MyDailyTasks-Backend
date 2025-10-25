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
import java.util.Date;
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
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Yohan Silva
 */
@WebServlet(name = "NewAccount", urlPatterns = {"/NewAccount"})
@MultipartConfig
public class NewAccount extends HttpServlet {
    
    private static final String UPLOAD_PATH = "profile-image";
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String selectedCity = request.getParameter("city");
        
        Part filePart = request.getPart("profileImage");
        
        if (fullName.isEmpty()) {
            responseObject.addProperty("message", "Full Name is Required");
        } else if (username.isEmpty()) {
            responseObject.addProperty("message", "Username is Required");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Email Address is Required");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Enter Valid Email Address");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password is Required");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "The Password Must be Contains at least upprecase,lowercase,number and sepecial character and to be minimum 8 characters long!");
        } else if (!password.equals(confirmPassword)) {
            responseObject.addProperty("message", "Password is didn't match");
        } else if (Integer.parseInt(selectedCity) == 0) {
            responseObject.addProperty("message", "Select a Valid City");
        } else if (filePart == null) {
            responseObject.addProperty("message", "Profile Image is Requred");
        } else {
            
            String appPath = getServletContext().getRealPath("");
            String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + UPLOAD_PATH);
            File uploadDir = new File(newPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdir();
            }
            
            String fileName = System.currentTimeMillis() + "_profile.png";
            System.out.println(fileName);
            File profile = new File(uploadDir, fileName);
            Files.copy(filePart.getInputStream(), profile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            
            Session s = HibernateUtil.getSessionFactory().openSession();
            
            City city = (City) s.get(City.class, Integer.valueOf(selectedCity));
            
            s.save(new User(fullName, username, email, confirmPassword, fileName, new Date(), city));
            s.beginTransaction().commit();
            
            responseObject.addProperty("status", true);
        }
        
        Gson gson = new Gson();
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }
    
}
