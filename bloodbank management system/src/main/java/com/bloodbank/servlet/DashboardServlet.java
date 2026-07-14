package com.bloodbank.servlet;

import com.bloodbank.dao.BloodDonationDAO;
import com.bloodbank.dao.BloodRequestDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.BloodStock;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {

    private final Gson gson = new GsonBuilder().serializeNulls().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            DonorDAO donorDAO        = new DonorDAO();
            BloodStockDAO stockDAO   = new BloodStockDAO();
            BloodRequestDAO reqDAO   = new BloodRequestDAO();
            BloodDonationDAO donDAO  = new BloodDonationDAO();

            Map<String, Object> data = new HashMap<>();
            data.put("totalDonors",    donorDAO.count());
            data.put("pendingRequests", reqDAO.countPending());
            data.put("totalDonations", donDAO.countTotal());

            List<BloodStock> stock = stockDAO.getAll();
            data.put("stock", stock);

            // Stock alert: any group with < 5 units
            long lowStockCount = stock.stream()
                    .filter(s -> s.getUnitsAvailable() < 5).count();
            data.put("lowStockCount", lowStockCount);

            resp.getWriter().write(gson.toJson(data));
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
