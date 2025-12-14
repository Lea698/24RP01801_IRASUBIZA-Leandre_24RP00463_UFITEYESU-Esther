/**
 * 
 */
/**
 * 
 */
module StudentManagementSystem {
    requires java.sql;
    requires java.desktop;
    
    exports model;
    exports db;
    exports service;
    exports ui;
    
    opens model;
    opens db;
    opens service;
    opens ui;
}