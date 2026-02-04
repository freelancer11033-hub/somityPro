package com.pbpro.somitypro;

public class AppConfig {
    // আপনার সার্ভারের মেইন লিঙ্ক
    public static final String BASE_URL = "http://one.freelancerprodip.com/somity_pro/";


    // ১. মেম্বার এবং লগইন সংক্রান্ত লিঙ্ক
    public static final String URL_LOGIN = BASE_URL + "login.php";
    public static final String URL_REGISTER = BASE_URL + "register.php";

    public static final String URL_GET_MEMBERS = BASE_URL + "get_members.php";
    public static final String URL_GET_PENDING = BASE_URL + "get_pending.php";
    public static final String URL_APPROVE_USER = BASE_URL + "approve_user.php";
    public static final String URL_CHECK_STATUS = BASE_URL + "check_status.php";

    public static final String URL_GET_LOCATIONS = BASE_URL + "get_locations.php";
    public static final String URL_GET_BRANCHES = BASE_URL + "get_branches.php";

    // ২. ঋণ (Loan) সংক্রান্ত লিঙ্ক (ভবিষ্যতের জন্য একবারে দিয়ে দিচ্ছি)
    public static final String URL_APPLY_LOAN = BASE_URL + "apply_loan.php";
    public static final String URL_GET_LOANS = BASE_URL + "get_loans.php";
    public static final String URL_APPROVE_LOAN = BASE_URL + "approve_loan.php";

    // ৩. সঞ্চয় ও কিস্তি (Savings & Installments) সংক্রান্ত লিঙ্ক
    public static final String URL_COLLECT_INSTALLMENT = BASE_URL + "collect_installment.php";
    public static final String URL_GET_HISTORY = BASE_URL + "get_transaction_history.php";
    public static final String URL_GET_SAVINGS = BASE_URL + "get_savings.php";

    // ৪. রিপোর্ট সংক্রান্ত লিঙ্ক
    public static final String URL_GET_REPORTS = BASE_URL + "get_reports.php";















}