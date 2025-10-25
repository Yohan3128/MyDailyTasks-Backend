/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Yohan Silva
 */
@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String email = requestJsonObject.get("email").getAsString();
        String password = requestJsonObject.get("password").getAsString();

        if (email.isEmpty()) {
            responseObject.addProperty("message", "Email Address is Required");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Enter Valid Email Address");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password is Required");
        }else{
            Session s=HibernateUtil.getSessionFactory().openSession();
            
            Criteria c= s.createCriteria(User.class);
            c.add(Restrictions.eq("email", email));
            c.add(Restrictions.eq("password", password));
            
            User user = (User)c.uniqueResult();
            
            if (user==null) {
                responseObject.addProperty("message", "Invalid Credentials .Please Try again");
            } else {
                user.setPassword("");
                responseObject.add("loggedUser",gson.toJsonTree(user));
                responseObject.addProperty("status", true);
            }
        }
        
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }

}
