const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

// --- SECURITY BOUNDS TESTS ---

test("Unauthenticated user: cannot read user profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Unauthenticated user: cannot read meals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("meals").get());
});

test("Authenticated user: cannot read another user's profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      createdAt: new Date(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
});

test("Authenticated user: cannot read another user's meals", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("meals").doc("meal_1").set({
      id: "meal_1",
      userId: BOB_UID,
      mealTitle: "Bob's Salad",
      healthyPlateScore: 85,
      primaryCategory: "VEGETABLE_FOOD",
      createdAt: new Date(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("meals").doc("meal_1").get());
});

test("Authenticated user: can read and write own profile and meals", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Create Profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Alice",
    email: "alice@example.com",
    mealsAnalyzed: 0,
    createdAt: new Date(),
  }));

  // Create Meal
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("meal_1").set({
    id: "meal_1",
    userId: ALICE_UID,
    mealTitle: "Quinoa Bowl",
    containerType: "ROUND_PLATE",
    healthyPlateScore: 90,
    healthStatus: "Optimal Balance",
    primaryCategory: "VEGETABLE_FOOD",
    vegFoodPct: 60,
    withoutVegFoodPct: 40,
    snacksPct: 0,
    liquidsPct: 0,
    vegetablesPct: 45,
    grainsPct: 25,
    proteinPct: 25,
    fruitsPct: 5,
    fatsPct: 0,
    dairyPct: 0,
    suggestions: ["Great portion control"],
    detectedItems: ["Broccoli", "Brown rice", "Tofu"],
    createdAt: new Date(),
  }));

  // Read own meal
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("meal_1").get());
});
