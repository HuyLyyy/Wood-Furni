// =============================================================================
// WOODFURNI — Xuất dữ liệu MongoDB ra từng file JSON
// =============================================================================
// Cách chạy:
//   node "Kiem tra ho so/Thu muc Database/export_database.js"
//
// Kết quả: một file .json cho mỗi collection trong thư mục này.
// Mỗi file có cấu trúc: { "collection": "...", "count": N, "documents": [...] }
// Format JSON thường (Extended JSON relaxed) — đọc được bằng mongosh / mongoimport.
// =============================================================================
const { MongoClient } = require('../../woodfurni/database/sample-data/node_modules/mongodb');
const fs = require('fs');
const path = require('path');

const URI = process.env.MONGODB_URI || 'mongodb://localhost:27017';
const DB = process.env.MONGODB_DATABASE || 'woodfurni';
const OUT_DIR = __dirname;

async function main() {
  const client = new MongoClient(URI);
  await client.connect();
  const db = client.db(DB);

  const collections = (await db.listCollections().toArray())
    .map((c) => c.name)
    .filter((name) => !name.startsWith('system.'))
    .sort();

  console.log(`Database: ${DB} — ${collections.length} collections`);

  for (const name of collections) {
    const docs = await db.collection(name).find({}).toArray();
    const outFile = path.join(OUT_DIR, `${name}.json`);
    fs.writeFileSync(
      outFile,
      JSON.stringify(
        { collection: name, count: docs.length, exportedAt: new Date().toISOString(), documents: docs },
        null,
        2
      ),
      'utf8'
    );
    console.log(`  ${name}: ${docs.length} documents -> ${path.basename(outFile)}`);
  }

  await client.close();
  console.log('Xong.');
}

main().catch((err) => {
  console.error('Lỗi khi xuất dữ liệu:', err);
  process.exit(1);
});
