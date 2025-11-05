// This runs only on the primary node during first initialization
db = db.getSiblingDB('bookingsdb');

// Insert sample data
db.bookings.insertMany([
    {
        customerId: "customer1",
        bookingDate: new Date(),
        service: "Hotel Booking",
        status: "confirmed",
        amount: 150.00
    },
    {
        customerId: "customer2",
        bookingDate: new Date(),
        service: "Flight Booking",
        status: "pending",
        amount: 450.00
    }
]);

print('Sample bookings data inserted');