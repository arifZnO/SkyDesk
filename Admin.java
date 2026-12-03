public class Admin extends Person {
    private String employeeCode;

    public Admin(String id, String name, String email, String phone, String employeeCode) {
        super(id, name, email, phone);
        this.employeeCode = employeeCode;
    }

    public String getEmployeeCode() { return employeeCode; }

    @Override
    public String getRole() {
        return "Admin";
    }
}
