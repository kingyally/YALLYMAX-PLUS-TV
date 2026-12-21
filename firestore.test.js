const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "kingyally25@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validUserPayload(userId, email = "alice@example.com") {
  const now = pastDate(10000);
  return {
    userId,
    fullName: "Asha Juma",
    email,
    phoneNumber: "0712345678",
    photoUrl: "https://example.com/avatar.png",
    subscriptionActive: false,
    subscriptionPlan: "",
    subscribedUntilMillis: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validPaymentPayload(userId, orderId = "hp_order_001", status = "pending") {
  const now = pastDate(10000);
  return {
    userId,
    orderId,
    phoneNumber: "0712345678",
    planName: "Kifurushi cha Mwezi 1",
    provider: "M-Pesa",
    amountTzs: 10000,
    status,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write users or payments", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("payments").get());
  await assertFails(unauthDb.collection("payments").doc("hp_order_001").set(validPaymentPayload(ALICE_UID)));
});

test("Owner can create and update their own user profile & subscription, but not immutable or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionActive: true,
      subscriptionPlan: "Kifurushi cha Mwezi 1",
      subscribedUntilMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject role escalation / ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hacker",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Regular user cannot list all users
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user isolation: Alice cannot read or modify Bob's profile or payments", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "bob@example.com"));
    await db.collection("payments").doc("bob_pay_1").set(validPaymentPayload(BOB_UID, "bob_pay_1", "completed"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ fullName: "Hijacked", updatedAt: pastDate(1000) }));
  await assertFails(aliceDb.collection("payments").doc("bob_pay_1").get());
  await assertFails(aliceDb.collection("payments").doc("bob_pay_1").update({ status: "failed", updatedAt: pastDate(1000) }));
  await assertFails(aliceDb.collection("payments").get());
});

test("Owner can create, update status, and query their own payments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("payments").doc("hp_order_001").set(validPaymentPayload(ALICE_UID, "hp_order_001", "pending"))
  );

  await assertSucceeds(
    aliceDb.collection("payments").doc("hp_order_001").update({
      status: "completed",
      updatedAt: pastDate(1000),
    })
  );

  // Reject invalid status value
  await assertFails(
    aliceDb.collection("payments").doc("hp_order_001").update({
      status: "hacked",
      updatedAt: pastDate(500),
    })
  );

  // Reject immutable orderId mutation
  await assertFails(
    aliceDb.collection("payments").doc("hp_order_001").update({
      orderId: "other_order",
      updatedAt: pastDate(500),
    })
  );

  // Reject spoofing another userId
  await assertFails(
    aliceDb.collection("payments").doc("spoof_pay").set(validPaymentPayload(BOB_UID, "spoof_pay", "completed"))
  );

  // Filtered owner query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("payments").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(
    aliceDb.collection("payments").get()
  );
});

test("Verified admin email can list all users and payments; unverified spoofed email cannot", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "bob@example.com"));
    await db.collection("payments").doc("alice_pay_1").set(validPaymentPayload(ALICE_UID, "alice_pay_1", "completed"));
    await db.collection("payments").doc("bob_pay_1").set(validPaymentPayload(BOB_UID, "bob_pay_1", "pending"));
  });

  // Unverified email spoof must fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("users").get());
  await assertFails(spoofAdminDb.collection("payments").get());

  // Verified admin succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("payments").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).delete());
});

test("Admins collection is read-own only and never client-writable", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("admins").doc(ADMIN_UID).set({ created: true });
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(adminDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(aliceDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(aliceDb.collection("admins").get());
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ created: true }));
});

test("Broadcast notifications: signed-in users can read, only verified admin can publish/delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const payload = {
    title: "Filamu Mpya",
    message: "Tazama filamu mpya sasa hivi!",
    createdBy: ADMIN_UID,
    createdAt: pastDate(2000),
  };

  // Unauthenticated denied
  await assertFails(unauthDb.collection("notifications").get());
  await assertFails(unauthDb.collection("notifications").doc("ntf_1").set(payload));

  // Regular user cannot create
  await assertFails(
    aliceDb.collection("notifications").doc("ntf_alice").set({
      title: "Fake",
      message: "Spam",
      createdBy: ALICE_UID,
      createdAt: pastDate(2000),
    })
  );

  // Verified admin creates, updates rejected (immutable), signed-in user can read/list
  await assertSucceeds(adminDb.collection("notifications").doc("ntf_1").set(payload));
  await assertSucceeds(aliceDb.collection("notifications").get());
  await assertFails(adminDb.collection("notifications").doc("ntf_1").update({ title: "Changed" }));
  await assertFails(aliceDb.collection("notifications").doc("ntf_1").delete());
  await assertSucceeds(adminDb.collection("notifications").doc("ntf_1").delete());
});
