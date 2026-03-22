package com.jh.db;

import com.jh.model.AbstractOrderBase;
import com.jh.model.AbstractOrderLine;
import com.jh.model.Customer;
import com.jh.model.SalesRepre;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class AbstractOrderDAO {
   protected Connection connection;

   public AbstractOrderDAO(Connection connection) {
      this.connection = connection;
   }

   protected void mapCustomer(AbstractOrderBase order, ResultSet rs) throws SQLException {
      Customer c = new Customer();
      c.setId(rs.getString("customer_code"));
      c.setName(rs.getString("customer_name"));
      c.setEmail(rs.getString("customer_email"));
      c.setAddress(rs.getString("customer_addr"));
      order.setCustomer(c);
   }

   protected void mapSalesRepre(AbstractOrderBase order, ResultSet rs) throws SQLException {
      SalesRepre sr = new SalesRepre();
      sr.setId(rs.getString("sr_code"));
      sr.setName(rs.getString("sr_name_en"));
      sr.setEmail(rs.getString("sr_email"));
      order.setSalesRepre(sr);
   }

   protected void mapOrderLineCommon(AbstractOrderLine orderLine, ResultSet rs) throws SQLException {
      orderLine.setPartNo(rs.getString("cgcode"));
      orderLine.setCustomerPartNo(rs.getString("cgcodesal"));
      orderLine.setDescription(rs.getString("gnamedesc"));
      orderLine.setVersion(rs.getString("u_version"));
      orderLine.setQuantity(rs.getBigDecimal("qtp").setScale(2, RoundingMode.HALF_UP));
   }
}
