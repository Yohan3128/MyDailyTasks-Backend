/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Tasks;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Yohan Silva
 */
@WebServlet(name = "LoadTasks", urlPatterns = {"/LoadTasks"})
public class LoadTasks extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        System.out.println("ok");
        String email = request.getParameter("email");
        JsonObject responseObject = new JsonObject();
        System.out.println(email);
        if (email.isEmpty()) {
            responseObject.addProperty("message", "Somthing Went wrong!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c = s.createCriteria(User.class);
            c.add(Restrictions.eq("email", email));
            User u = (User) c.uniqueResult();
            System.out.println(u.getId());
            
            Criteria c1 = s.createCriteria(Tasks.class);
            c1.add(Restrictions.eq("user", u.getId()));
            List<Tasks> taskList = c1.list();
            System.out.println(c1.list());
            Gson gson = new Gson();
            response.setContentType("application/json");
            response.getWriter().print(gson.toJsonTree(taskList));
//            response.getWriter().write(gson.toJson(responseObject));
        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

    }
}
