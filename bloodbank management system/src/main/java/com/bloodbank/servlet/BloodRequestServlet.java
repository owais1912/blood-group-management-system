package com.bloodbank.servlet;

import com.bloodbank.dao.BloodRequestDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.model.BloodRequest;
import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.List;
import java.util.Map;

@WebServlet("/api/requests")
public class BloodRequestServlet extends HttpServlet {

    private final BloodRequestDAO dao       = new BloodRequestDAO();
    private final BloodStockDAO   stockDAO  = new BloodStockDAO();
    private final Gson            gson      = new GsonBuilder().serializeNulls().create();

    /** GET /api/requests[?status=Pending|Approved|Rejected] */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String status = req.getParameter("status");
            List<BloodRequest> list = (status != null && !status.isBlank())
                    ? dao.getByStatus(status)
                    : dao.getAll();
            resp.getWriter().write(gson.toJson(list));
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** POST /api/requests — body: JSON BloodRequest */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            BloodRequest r = gson.fromJson(req.getReader(), BloodRequest.class);
            if (r.getRequestDate() == null) {
                r.setRequestDate(new Date(System.currentTimeMillis()));
            }
            int id = dao.insert(r);
            resp.setStatus(201);
            resp.getWriter().write("{\"id\":" + id + "}");
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * PUT /api/requests?id=X — body: {"status":"Approved"|"Rejected"}
     * When approving, deducts units from blood_stock.
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            @SuppressWarnings("unchecked")
            Map<String, Object> body = gson.fromJson(req.getReader(), Map.class);
            String newStatus = (String) body.get("status");

            BloodRequest existing = dao.getById(id);
            if (existing == null) {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Request not found\"}");
                return;
            }

            if ("Approved".equals(newStatus)) {
                boolean deducted = stockDAO.subtractUnits(
                        existing.getBloodGroupId(), existing.getUnitsRequired());
                if (!deducted) {
                    resp.setStatus(409);
                    resp.getWriter().write("{\"error\":\"Insufficient blood stock\"}");
                    return;
                }
            }

            boolean ok = dao.updateStatus(id, newStatus);
            resp.getWriter().write("{\"success\":" + ok + "}");
        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
