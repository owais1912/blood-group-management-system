package com.bloodbank.servlet;

import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.Donor;
import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.*;
import java.util.List;

@WebServlet("/api/donors")
public class DonorServlet extends HttpServlet {

    private final DonorDAO dao  = new DonorDAO();
    private final Gson     gson = new GsonBuilder().serializeNulls().create();

    /** GET /api/donors[?search=query] */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String search = req.getParameter("search");
            List<Donor> list = (search != null && !search.isBlank())
                    ? dao.search(search.trim())
                    : dao.getAll();
            resp.getWriter().write(gson.toJson(list));
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** POST /api/donors — body: JSON Donor */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Donor d = gson.fromJson(req.getReader(), Donor.class);
            int id  = dao.insert(d);
            resp.setStatus(201);
            resp.getWriter().write("{\"id\":" + id + "}");
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** PUT /api/donors?id=X — body: JSON Donor */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Donor d = gson.fromJson(req.getReader(), Donor.class);
            int id  = Integer.parseInt(req.getParameter("id"));
            d.setId(id);
            boolean ok = dao.update(d);
            resp.getWriter().write("{\"success\":" + ok + "}");
        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** DELETE /api/donors?id=X */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id  = Integer.parseInt(req.getParameter("id"));
            boolean ok = dao.delete(id);
            resp.getWriter().write("{\"success\":" + ok + "}");
        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
