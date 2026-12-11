package com.bolbbang.dao;

import com.bolbbang.util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** promise_templates: 발행 첫 화면(S3)에 보일 약속 종류 */
public class TemplateDao {

    public record Template(int id, String kind, String title, String defaultText) {}

    /** 켜진 템플릿만, 관리자가 정한 순서대로 */
    public List<Template> listActive() throws SQLException {
        String sql = "SELECT template_id, kind, title, default_text FROM promise_templates "
                + "WHERE is_active = TRUE ORDER BY sort_order, template_id";
        List<Template> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Template(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
        }
        return out;
    }
}
