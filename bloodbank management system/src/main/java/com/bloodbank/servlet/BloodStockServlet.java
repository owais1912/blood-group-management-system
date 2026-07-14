package com.bloodbank.servlet;

import com.bloodbank.dao.BloodStockDAO;
import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/stock")
public class BloodStockServlet extends HttpServlet {

    private final BloodStockDAO dao  = new BloodStockDAO();
    private final Gson          gson = new GsonBuilder().serializeNulls().create();

    /** GET /api/stock */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            resp.getWriter().write(gson.toJson(dao.getAll()));
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** PUT /api/stock?id=X — body: {"unitsAvailable": N} */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            @SuppressWarnings("unchecked")
            Map<String, Object> body = gson.fromJson(req.getReader(), Map.class);
            int units = ((Number) body.get("unitsAvailable")).intValue();
            boolean ok = dao.updateUnits(id, units);
            resp.getWriter().write("{\"success\":" + ok + "}");
        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
