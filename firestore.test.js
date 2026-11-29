const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_taichi_123";
const BOB_UID = "bob_taichi_456";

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

test("Unauthenticated user: cannot read or write user progress or lessons", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      selectedStyle: "YANG",
      currentDay: 1,
      completedDays: [],
      totalPracticeMinutes: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lessons").get());
});

test("Authenticated owner: valid Kotlin UserProgress create and partial updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirror TaiChiRepository.ensureUserProgressInitialized
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      selectedStyle: "YANG",
      currentDay: 1,
      completedDays: [],
      totalPracticeMinutes: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror TaiChiRepository.updateSelectedStyle
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedStyle: "CHEN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mirror TaiChiRepository.markDayCompleted
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentDay: 2,
      completedDays: [1],
      totalPracticeMinutes: 12,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject invalid style enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedStyle: "KUNG_FU",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedStyle: "QIGONG",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner: valid SavedLesson create, list, and completion update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const lessonId = "YANG_day_1";

  // Mirror TaiChiRepository.saveLesson (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc(lessonId).set({
      userId: ALICE_UID,
      style: "YANG",
      dayNumber: 1,
      title: "Tag 1: Die Wurzel finden – Wuji-Stand & Atmung",
      durationLabel: "ca. 10–15 Minuten",
      warmupText: "Schultern sanft kreisen und Knie weich lockern.",
      mainFormText: "**Einatmen**: Arme heben. **Ausatmen**: Schultern senken.",
      closingText: "Hände ruhig auf das Dantian legen.",
      dailyTip: "Zwischendurch einmal tief in den Bauch atmen.",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror TaiChiRepository.observeLessons
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessons").get()
  );

  // Mirror completion update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc(lessonId).update({
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra `id` field in create payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc("YANG_day_2").set({
      id: "YANG_day_2",
      userId: ALICE_UID,
      style: "YANG",
      dayNumber: 2,
      title: "Tag 2",
      durationLabel: "ca. 10–15 Minuten",
      warmupText: "Aufwärmen",
      mainFormText: "Hauptübung",
      closingText: "Abschluss",
      dailyTip: "Tipp",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's progress or lessons", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 10000);
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      selectedStyle: "YANG",
      currentDay: 1,
      completedDays: [],
      totalPracticeMinutes: 0,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(BOB_UID).collection("lessons").doc("YANG_day_1").set({
      userId: BOB_UID,
      style: "YANG",
      dayNumber: 1,
      title: "Bobs Lektion",
      durationLabel: "ca. 10 Minuten",
      warmupText: "Lockerung",
      mainFormText: "Form",
      closingText: "Stille",
      dailyTip: "Ruhe",
      completed: false,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ selectedStyle: "CHEN", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("lessons").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("lessons").doc("YANG_day_1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("lessons").doc("YANG_day_1").update({ completed: true, updatedAt: new Date(Date.now() - 500) }));
});
