package fooddelivery.model;

/**
 * Clasa abstracta de baza pentru utilizatori (Customer, Courier).
 * Demonstreaza mostenire si polimorfism.
 */
public abstract class User implements Displayable {
    protected int id;
    protected String name;
    protected String email;
    protected String phone;
    protected Address address;

    protected User() {}

    protected User(String name, String email, String phone, Address address) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
}
