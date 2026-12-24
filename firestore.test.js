const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_customer_1";
const BOB_UID = "bob_customer_2";
const ADMIN_UID = "serina_admin_1";
const ADMIN_EMAIL = "kingrafy786tt@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validMenuItem(ts = pastDate()) {
  return {
    name: "Special Beef Nihari",
    urduName: "سپیشل بیف نہاری",
    category: "Nashta",
    priceRs: 650,
    description: "Slow-cooked overnight royal nihari with fresh ginger and lemon.",
    rating: 4.9,
    ratingCount: 340,
    imageKey: "nihari_biryani",
    available: true,
    featured: true,
    prepMins: 15,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validDeal(ts = pastDate()) {
  return {
    title: "Royal Family Karahi Deal",
    urduTitle: "شاہی فیملی کڑاہی ڈیل",
    category: "Family Deals",
    description: "Full Mutton Karahi, 6 Naan, Raita & 1.5L Cold Drink.",
    dealPriceRs: 3999,
    oldPriceRs: 4850,
    imageKey: "bbq_karahi",
    badge: "SAVE 18%",
    expiresAtMillis: Date.now() + 86400000,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrder(userId, ts = pastDate()) {
  return {
    userId,
    customerName: "Ahmed Khan",
    phone: "03001234567",
    address: "Steel Bagh, Kasur City",
    paymentMethod: "Cash on Delivery",
    itemsSummary: "2x Special Beef Nihari, 4x Roghni Naan",
    itemsList: ["2x Special Beef Nihari (Rs 1300)", "4x Roghni Naan (Rs 200)"],
    subtotalRs: 1500,
    deliveryFeeRs: 120,
    totalRs: 1620,
    status: "ORDER_RECEIVED",
    etaMins: 25,
    riderProgress: 0.08,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBooking(userId, ts = pastDate()) {
  return {
    userId,
    customerName: "Usman Tariq",
    phone: "03219876543",
    eventType: "Nikkah",
    eventDate: "2027-01-15",
    eventTime: "7:00 PM",
    guestCount: 250,
    hallId: "big_hall",
    hallName: "Royal Big Hall",
    hallPriceRs: 85000,
    foodMenuSelection: "Mutton Qorma, Chicken Biryani, Raita, Firni",
    decorationRequired: true,
    budgetRs: 250000,
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  };
}

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("menu_items").get());
  await assertFails(db.collection("orders").get());
  await assertFails(db.collection("bookings").get());
  await assertFails(db.collection("menu_items").doc("item_1").set(validMenuItem()));
});

test("Admin can manage menu_items, deals, and spoofed unverified email is rejected", async () => {
  const adminDb = adminContext().firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(adminDb.collection("menu_items").doc("nihari_1").set(validMenuItem()));
  await assertSucceeds(adminDb.collection("deals").doc("deal_1").set(validDeal()));

  // Update menu price as admin
  await assertSucceeds(adminDb.collection("menu_items").doc("nihari_1").update({
    priceRs: 700,
    updatedAt: pastDate(1000),
  }));

  // Customer can read menu & deals, cannot modify
  await assertSucceeds(aliceDb.collection("menu_items").get());
  await assertSucceeds(aliceDb.collection("deals").get());
  await assertFails(aliceDb.collection("menu_items").doc("nihari_2").set(validMenuItem()));
  await assertFails(aliceDb.collection("deals").doc("deal_2").set(validDeal()));

  // Email spoofing test (unverified email matching admin) MUST FAIL
  await assertFails(spoofDb.collection("menu_items").doc("spoof_item").set(validMenuItem()));
  await assertFails(spoofDb.collection("riders").get());
});

test("Customers can create & list own orders, cannot spoof status or read others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();

  // Valid create (no @DocumentId id field)
  await assertSucceeds(aliceDb.collection("orders").doc("order_1").set(validOrder(ALICE_UID)));

  // Reject extra id field (@DocumentId guard)
  await assertFails(aliceDb.collection("orders").doc("order_bad_id").set({
    id: "order_bad_id",
    ...validOrder(ALICE_UID),
  }));

  // Reject future timestamp
  await assertFails(aliceDb.collection("orders").doc("order_future").set(
    validOrder(ALICE_UID, new Date(Date.now() + 120000))
  ));

  // Reject skipping initial status
  await assertFails(aliceDb.collection("orders").doc("order_skip").set({
    ...validOrder(ALICE_UID),
    status: "ON_THE_WAY",
  }));

  // Filtered own list succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());

  // Cross-user read & update denied
  await assertFails(bobDb.collection("orders").doc("order_1").get());
  await assertFails(bobDb.collection("orders").doc("order_1").update({
    status: "CANCELLED",
    updatedAt: pastDate(1000),
  }));

  // Customer cannot assign rider or mark delivered
  await assertFails(aliceDb.collection("orders").doc("order_1").update({
    status: "DELIVERED",
    riderName: "Hacker",
    updatedAt: pastDate(1000),
  }));

  // Admin can assign rider and update order status + list all orders
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(adminDb.collection("orders").doc("order_1").update({
    status: "ON_THE_WAY",
    etaMins: 15,
    riderId: "rider_1",
    riderName: "Muhammad Usman",
    riderPhone: "03017778899",
    riderBikeNumber: "KSR-4421",
    riderProgress: 0.65,
    updatedAt: pastDate(500),
  }));

  // Owner can cancel only while ORDER_RECEIVED (order_1 is now ON_THE_WAY -> fail)
  await assertFails(aliceDb.collection("orders").doc("order_1").update({
    status: "CANCELLED",
    updatedAt: pastDate(200),
  }));
});

test("Function bookings: owner creates PENDING, cross-user denied, admin approves", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();

  await assertSucceeds(aliceDb.collection("bookings").doc("book_1").set(validBooking(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("bookings").get());
  await assertFails(bobDb.collection("bookings").doc("book_1").get());

  // Cannot self-confirm
  await assertFails(aliceDb.collection("bookings").doc("book_1").update({
    status: "CONFIRMED",
    updatedAt: pastDate(500),
  }));

  // Admin confirms & moves to ADVANCE_PAID
  await assertSucceeds(adminDb.collection("bookings").get());
  await assertSucceeds(adminDb.collection("bookings").doc("book_1").update({
    status: "CONFIRMED",
    updatedAt: pastDate(400),
  }));
  await assertSucceeds(adminDb.collection("bookings").doc("book_1").update({
    status: "ADVANCE_PAID",
    updatedAt: pastDate(200),
  }));
});

test("Riders collection PII restricted to admin only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const ts = pastDate();

  await assertSucceeds(adminDb.collection("riders").doc("rider_1").set({
    name: "Muhammad Usman",
    phone: "03017778899",
    bikeNumber: "KSR-4421",
    rating: 4.9,
    available: true,
    createdAt: ts,
    updatedAt: ts,
  }));

  await assertFails(aliceDb.collection("riders").get());
  await assertFails(aliceDb.collection("riders").doc("rider_1").get());
  await assertSucceeds(adminDb.collection("riders").get());
});
