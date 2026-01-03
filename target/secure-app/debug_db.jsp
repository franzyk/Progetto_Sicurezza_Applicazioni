<%@ page import="java.sql.*" %>
    <%@ page import="security.db.DatabaseManager" %>
        <%@ page contentType="text/html;charset=UTF-8" language="java" %>
            <html>

            <head>
                <title>DB Debug</title>
            </head>

            <body>
                <h1>Files Table Dump</h1>
                <table border="1">
                    <tr>
                        <th>ID</th>
                        <th>User ID</th>
                        <th>Filename</th>
                        <th>Safename</th>
                        <th>Safename Length</th>
                    </tr>
                    <% try (Connection conn=DatabaseManager.getConnection(); Statement stmt=conn.createStatement();
                        ResultSet rs=stmt.executeQuery("SELECT * FROM files")) { while (rs.next()) { String
                        s=rs.getString("safename"); %>
                        <tr>
                            <td>
                                <%= rs.getInt("id") %>
                            </td>
                            <td>
                                <%= rs.getInt("user_id") %>
                            </td>
                            <td>
                                <%= rs.getString("filename") %>
                            </td>
                            <td>
                                <%= s %>
                            </td>
                            <td>
                                <%= s !=null ? s.length() : "null" %>
                            </td>
                        </tr>
                        <% } } catch (Exception e) { out.println("Error: " + e.getMessage());
    }
%>
</table>
</body>
</html>