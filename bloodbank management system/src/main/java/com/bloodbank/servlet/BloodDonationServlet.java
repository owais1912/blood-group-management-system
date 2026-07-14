package com.bloodbank.servlet;

import com.bloodbank.dao.BloodDonationDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.BloodDonation;
import com.bloodbank.model.Donor;
import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.List;

@WebServlet("/api/donations")
public class BloodDonationServlet extends HttpServlet {

    private final BloodDonationDAO dao      = new BloodDonationDAO();
    private final BloodStockDAO    stockDAO = new BloodStockDAO();
    private final DonorDAO         donorDAO = new DonorDAO();
    private final Gson             gson     = new GsonBuilder().serializeNulls().create();

    /** GET /api/donations */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            List<BloodDonation> list = dao.getAll();
            resp.getWriter().write(gson.toJson(list));
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * POST /api/donations — body: JSON BloodDonation
     * Also updates donor's last_donation_date and adds units to blood_stock.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            BloodDonation d = gson.fromJson(req.getReader(), BloodDonation.class);
            if (d.getDonationDate() == null) {
                d.setDonationDate(new Date(System.currentTimeMillis()));
            }
            int id = dao.insert(d);

            // Update blood stock (+units)
            stockDAO.addUnits(d.getBloodGroupId(), d.getUnitsDonated());

            // Update donor's last donation date
            Donor donor = donorDAO.getById(d.getDonorId());
            if (donor != null) {
                donor.setLastDonationDate(d.getDonationDate());
                donorDAO.update(donor);
            }

            resp.setStatus(201);
            resp.getWriter().write("{\"id\":" + id + "}");
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
