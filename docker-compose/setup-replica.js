// Initialize the replica set
print('Initializing replica set...');
rs.initiate({
    _id: "rs0",
    members: [
        { _id: 0, host: "mongo1:27017", priority: 2 },
        { _id: 1, host: "mongo2:27017", priority: 1 },
        { _id: 2, host: "mongo3:27017", priority: 1 }
    ]
});

print('Waiting for primary election...');

// Wait for primary to be elected (up to 60 seconds)
var attempts = 0;
var maxAttempts = 30;
var primaryFound = false;

while (attempts < maxAttempts && !primaryFound) {
    try {
        sleep(2000); // Wait 2 seconds between attempts

        var status = rs.status();
        print('Replica set status check, attempt ' + (attempts + 1));

        if (status.ok === 1) {
            // Check if we have a primary
            var members = status.members;
            for (var i = 0; i < members.length; i++) {
                if (members[i].stateStr === 'PRIMARY') {
                    print('Primary found: ' + members[i].name);
                    primaryFound = true;
                    break;
                }
            }

            if (!primaryFound) {
                print('No primary yet, current states: ' +
                    members.map(m => m.name + ':' + m.stateStr).join(', '));
            }
        }
    } catch (e) {
        print('Status check failed (attempt ' + (attempts + 1) + '): ' + e);
    }

    attempts++;
}

if (!primaryFound) {
    print('ERROR: Primary election timeout after ' + maxAttempts + ' attempts');
    throw new Error('Primary election failed');
}

// Additional wait to ensure primary is stable
print('Primary elected! Waiting for stabilization...');
sleep(3000);

// Now proceed with database setup
print('Setting up bookings database...');

try {
    db = db.getSiblingDB('bookingsdb');

    print('Creating bookings collection...');
    db.createCollection('bookings');

    print('Creating indexes...');
    db.bookings.createIndex({ "customerId": 1 });
    db.bookings.createIndex({ "bookingDate": 1 });
    db.bookings.createIndex({ "status": 1 });

    print('Inserting sample data...');
    var insertResult = db.bookings.insertMany([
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

    print('Sample data inserted: ' + insertResult.insertedIds.length + ' documents');

    // Verify setup
    var count = db.bookings.countDocuments();
    print('Total documents in bookings collection: ' + count);

    print('Replica set and database setup completed successfully!');

} catch (e) {
    print('ERROR during database setup: ' + e);
    throw e;
}