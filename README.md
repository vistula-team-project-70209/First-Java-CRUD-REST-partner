# First-Java-CRUD-REST

Spring Boot CRUD application for managing **Customers**, providing both a **Thymeleaf Web GUI** and a **JSON REST API** backed by the same H2/JPA database.

- **Student ID:** `78453`
- **Application Name:** `First-Java-CRUD-REST`
- **Version:** `1.0.0`

---

## Requirements

- **JDK 21** or newer
- Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux)

---

## Running the Application

Start the application from the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:

```bash
./mvnw spring-boot:run
```

Once running, the application is available at `http://localhost:8080`:

- **Web GUI (Customer Manager):** <http://localhost:8080/customers>
- **Swagger UI:** <http://localhost:8080/swagger-ui/index.html>
- **OpenAPI JSON:** <http://localhost:8080/v3/api-docs>
- **H2 Console:** <http://localhost:8080/console> (JDBC URL: `jdbc:h2:mem:customersdb`, User: `sa`, Password: empty)

---

## Running Tests

```powershell
.\mvnw.cmd test
```

---

## API Endpoints

All REST endpoints exchange JSON (`Content-Type: application/json`).

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/customers` | Return all customers | `200 OK` |
| `GET` | `/api/customers?name=John` | Filter customers by first or last name (case-insensitive) | `200 OK` |
| `GET` | `/api/customers/{id}` | Return a customer by ID | `200 OK`, `404 Not Found`, `400 Bad Request` |
| `POST` | `/api/customers` | Create a new customer | `201 Created`, `400 Bad Request` |
| `PUT` | `/api/customers/{id}` | Update an existing customer | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/api/customers/{id}` | Delete a customer | `204 No Content`, `404 Not Found` |
| `GET` | `/api/info` | Return student ID, application name, and version | `200 OK` |
| `GET` | `/api/customers/statistics` | Return total customer count and contributor student ID *(added via partner PR)* | `200 OK` |

---

## Example API Requests

### Get application info
```bash
curl -i http://localhost:8080/api/info
```
Response:
```json
{
  "studentId": "78453",
  "applicationName": "First-Java-CRUD-REST",
  "version": "1.0.0"
}
```

### List all customers
```bash
curl -i http://localhost:8080/api/customers
```

### Filter customers by name
```bash
curl -i "http://localhost:8080/api/customers?name=John"
```

### Create a customer
```bash
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Maria","lastName":"Nowak","email":"maria.nowak@vistula.edu.pl"}'
```

### Get a customer by ID
```bash
curl -i http://localhost:8080/api/customers/1
```

### Update a customer
```bash
curl -i -X PUT http://localhost:8080/api/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Updated","email":"john.updated@example.com"}'
```

### Delete a customer
```bash
curl -i -X DELETE http://localhost:8080/api/customers/1
```

### Error response example (404 Not Found)
```bash
curl -i http://localhost:8080/api/customers/999999
```
Response:
```json
{
  "message": "Customer with id 999999 not found"
}
```

---

## Testing Tools & Documentation

- **IntelliJ IDEA HTTP Client:** [`doc/requests.http`](doc/requests.http)
- **Postman Collection:** [`doc/First-Java-CRUD-REST.postman_collection.json`](doc/First-Java-CRUD-REST.postman_collection.json)
- **Screenshots directory:** [`doc/`](doc/)
  - [App & GUI running locally](doc/01-gui-running-locally.png)
  - [Add customer in GUI](doc/02-gui-add-customer-form.png) / [Customer added in GUI](doc/03-gui-customer-added.png)
  - [GET `/api/customers`](doc/04-api-get-customers.png)
  - [GET `/api/info`](doc/05-api-get-info.png)
  - [GET `/api/customers/{id}`](doc/06-api-get-customer-by-id.png)
  - [PUT `/api/customers/{id}`](doc/07-api-put-customer.png)
  - [Filter `GET /api/customers?name=John`](doc/08-api-filter-by-name.png)
  - [DELETE `/api/customers/{id}`](doc/09-api-delete-customer.png)
  - [Error `404 Not Found`](doc/10-api-error-404.png)
  - [POST `/api/customers` (`201 Created`)](doc/11-api-post-customer.png)
  - [Error `400 Bad Request`](doc/12-api-error-400.png)

---

## Team Collaboration (Pull Requests)

- **Partner PR in this repository (`GET /api/customers/statistics`):** _<add merged PR link here>_
- **My PR in partner's repository (`GET /api/customers/statistics`):** _<add merged PR link here>_
