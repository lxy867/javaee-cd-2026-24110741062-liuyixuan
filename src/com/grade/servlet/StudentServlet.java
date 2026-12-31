package com.grade.servlet;

import com.grade.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class StudentServlet extends HttpServlet {

    private static final String[] SUBJECTS = {"chinese", "math", "english"};

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("role"))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp?denied=1");
            return;
        }

        String sno = (String) session.getAttribute("sno");
        List<Map<String, Object>> rows = DBUtil.query(
                "SELECT * FROM student WHERE sno = ?", sno);
        if (rows.isEmpty()) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/login.jsp?denied=1");
            return;
        }

        Map<String, Object> me = rows.get(0);
        double avg = avgOf(me);

        List<Map<String, Object>> all = DBUtil.query("SELECT * FROM student");
        int better = 0;
        for (Map<String, Object> row : all) {
            if (avgOf(row) > avg) {
                better++;
            }
        }

        req.setAttribute("me", me);
        req.setAttribute("avg", avg);
        req.setAttribute("rank", better + 1);
        req.getRequestDispatcher("/student.jsp").forward(req, resp);
    }

    private double avgOf(Map<String, Object> row) {
        double sum = 0;
        int cnt = 0;
        for (String s : SUBJECTS) {
            Object v = row.get(s);
            if (v != null) {
                sum += ((Number) v).doubleValue();
                cnt++;
            }
        }
        if (cnt == 0) {
            return 0;
        }
        return Math.round(sum / cnt * 10) / 10.0;
    }
}
