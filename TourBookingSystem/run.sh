#!/bin/bash
echo "============================================"
echo " Tour Package Booking System"
echo "============================================"
echo ""
echo "Prerequisites:"
echo "  1. Run sql/tourbooking_mysql.sql in MySQL Workbench"
echo "  2. Set db.password in src/main/resources/db.properties"
echo ""
mvn clean javafx:run
