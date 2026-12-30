# GlowCart Project Guide

For testing, dividing the work and preparing for the viva.

## 1. The project in one minute

GlowCart is an online cosmetics store. Customers search products, filter them by category and skin type, read what the ingredients are for, and order with Cash on Delivery. Admins manage products, stock, categories and orders from a dashboard.

It follows **MVC**:

```
Browser -> Filter (login check) -> Servlet (controller) -> DAO (SQL) -> MySQL
Browser <- JSP (view: JSTL + EL) <- Servlet             <- Model objects
```

Example, opening a product:
1. The browser asks for `/product?id=3`.
2. `ProductDetailServlet` checks the id and calls `ProductDAO.findById(3)`.
3. The DAO runs a `PreparedStatement` and returns a `Product` object.
4. The servlet puts it in the request and forwards to `product.jsp`.
5. The JSP prints it with EL, for example `${product.price}`.

## 2. Tables and relationships

| Table | Purpose | Related to |
|---|---|---|
| users | Customers | – |
| admin | Administrators | – |
| categories | Product groups | – |
| products | Products, price and stock | categories |
| product_skin_types | One row per product and skin type | products |
| cart | Products a customer wants to buy | users, products |
| wishlist | Saved products | users, products |
| orders | One row per order | users |
| order_items | Products inside an order | orders, products |

For an ER diagram, open MySQL Workbench > Database > Reverse Engineer > choose `glowcart`.

## 3. Demonstration and testing steps

Run `glowcart.sql` first so that the numbers match.

### Customer
1. Register with a wrong phone number. A message appears under the field. Correct it and create the account.
2. Log in. Open Shop all, choose **Oily** and press Apply filters.
3. Open **Niacinamide Balance Serum** and show its key ingredients.
4. Set the quantity to 2 and add it to the cart. Its stock is 6.
5. Press the heart on another product and open the wishlist.
6. In the cart, change a quantity, press Update and check the total.
7. Check out, fill in the address and place the order.
8. Open the product again: its stock is now 4.
9. Open My orders > View order > Cancel this order. The stock goes back to 6.

### Admin
1. Open `/GlowCart/admin/dashboard` without logging in. The admin login page appears instead.
2. Log in and show the live figures and the low-stock alerts.
3. In Stock, set **Keratin Hair Mask** to 25. It disappears from the alerts.
4. Add a product with a picture. It appears first in New arrivals.
5. Edit its price, then deactivate it. It disappears from the shop.
6. Open a pending order and change it to Confirmed, Shipped and Delivered.
7. Try to delete a category. The Delete button appears only for empty categories.

## 4. Division of work

| | Member 1: customer side | Member 2: admin side and orders |
|---|---|---|
| Pages | Home, products, details, login, registration, cart, wishlist | Checkout, orders, all admin pages |
| Servlets | Home, Register, Login, Logout, ProductList, ProductDetail, Cart, Wishlist | Checkout, OrderList, OrderDetail, UploadedImage, everything in `servlet/admin` |
| DAO | UserDAO, ProductDAO (customer part), CartDAO, WishlistDAO | AdminDAO, CategoryDAO, ProductDAO (admin part), OrderDAO, DashboardDAO |
| Other | PasswordUtil, ValidationUtil, StoreDataFilter, CustomerAuthFilter, `style.css` | ImageUtil, AdminAuthFilter, `admin.css` |
| Database | users, products, product_skin_types, cart, wishlist | admin, categories, orders, order_items |

Both members should be able to explain MVC, `DBConnection`, sessions and the order transaction.

## 5. Viva questions

**What is a servlet?** A Java class that receives an HTTP request and creates a response. `doGet` shows pages and `doPost` saves changes.

**Why are the JSP files inside WEB-INF?** The browser cannot open anything in WEB-INF directly. Pages can be reached only through a servlet, so the login check always runs.

**What do JSTL and EL do?** JSTL gives tags such as `<c:forEach>` and `<c:if>`. EL reads values, such as `${product.price}`. Together they keep Java code out of the pages. Scriptlets are switched off in `web.xml`.

**What is a DAO?** A Data Access Object. All SQL is in the DAO classes, so servlets never contain SQL.

**How do you prevent SQL injection?** Every value goes into a `PreparedStatement` with `?`. It is treated as data, never as SQL. The sort order cannot use `?`, so it is chosen from a fixed list.

**How are passwords stored?** As a PBKDF2 hash with a random salt and 120,000 rounds. The original password cannot be read from the database. At login, the typed password is hashed with the same salt and the two hashes are compared.

**How does login work?** After a correct password, the `User` object is saved in the `HttpSession`. The filters check the session before private pages open.

**What is a filter?** Code that runs before the servlet. `CustomerAuthFilter` protects the cart and orders. `AdminAuthFilter` protects `/admin/*`.

**Where do you use a transaction?** In `OrderDAO.placeOrder`. Saving the order, saving its items, reducing the stock and emptying the cart must all succeed. If one step fails, `rollback()` undoes everything.

**What if two customers buy the last item together?** `SELECT ... FOR UPDATE` locks the product row. The second customer waits, then sees that the stock is finished.

**What happens when an order is cancelled?** The status changes and the stock returns, in one transaction. The order row is locked, so the stock cannot be added back twice.

**Why does order_items store the name and price again?** So that old orders stay correct if the admin changes the product later.

**Why is there a product_skin_types table?** One product can suit many skin types. Storing "Oily, Dry" in one column would break first normal form.

**Is key_ingredients in first normal form?** Not strictly. It is display text with one ingredient per line. If we needed to search by ingredient, we would create another table.

**How are Best sellers found?** SQL adds the quantities in `order_items`, ignoring cancelled orders.

**Are the ratings real?** No. They are demo values and the website says so. A product added by the admin has no rating.

**Why redirect after a POST?** So that refreshing the page does not send the form again. This is called Post/Redirect/Get.

**How is XSS prevented?** Text from users is printed with `<c:out>`, which turns `<` into `&lt;`.

**How is the design organised?** `style.css` has the colours and fonts as CSS variables at the top, so one change updates every page. `admin.css` adds only what the admin pages need. CSS Grid makes the layouts, and media queries at the end change them for tablets and phones.

**How do the animations work without JavaScript?** With CSS transitions for hover effects and `@keyframes` for the opening of the home page. They are switched off for visitors who ask their device to reduce motion.

**Why does the phone menu work without JavaScript?** It uses a hidden checkbox and the CSS `:checked` selector.

## 6. Limits and future scope

- Cash on Delivery only. Online payment could be added.
- Ratings are demo values. Real customer reviews could be added.
- There is no email or forgotten-password feature.
- Each database call opens a new connection, which is simple to understand. A busy website would use a connection pool.
