module hr.java.salesforecast {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.slf4j;
    requires java.sql;
    requires jdk.jfr;
    requires java.naming;


    exports hr.java.salesforecast.main;
    opens hr.java.salesforecast.main to javafx.fxml;
    exports hr.java.salesforecast.controller;
    opens hr.java.salesforecast.controller to javafx.fxml;
    exports hr.java.salesforecast.controller.admin;
    opens hr.java.salesforecast.controller.admin to javafx.fxml;
    exports hr.java.salesforecast.controller.basicuser;
    opens hr.java.salesforecast.controller.basicuser to javafx.fxml;
    exports hr.java.salesforecast.controller.workuser;
    opens hr.java.salesforecast.controller.workuser to javafx.fxml;
    exports hr.java.salesforecast.model;
    exports hr.java.salesforecast.enums;
    exports hr.java.salesforecast.exception;
    exports hr.java.salesforecast.recordlogger;
    exports hr.java.salesforecast.repository;
    exports hr.java.salesforecast.threads;
    exports hr.java.salesforecast.utilis;
}