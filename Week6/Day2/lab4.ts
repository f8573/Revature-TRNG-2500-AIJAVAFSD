export {};

interface Customer {
  id: number;
  name: string;
  email: string;
  password: string;
}

type CustomerContact = Pick<Customer, "name" | "email">;
type PublicCustomer = Omit<Customer, "password">;

const contact: CustomerContact = { name: "Priya", email: "priya@gmail.com" };
const publicInfo: PublicCustomer = { id: 101, name: "Priya", email: "priya@gmail.com" };

console.log("Customer Contact Information:");
console.log("Name: " + contact.name);
console.log("Email: " + contact.email);
console.log();
console.log("Customer Public Information:");
console.log("ID: " + publicInfo.id);
console.log("Name: " + publicInfo.name);
console.log("Email: " + publicInfo.email);

// A password in this object literal is an unknown property.
// const invalidPublicInfo: PublicCustomer = { id: 101, name: "Priya", email: "priya@gmail.com", password: "secret" };
