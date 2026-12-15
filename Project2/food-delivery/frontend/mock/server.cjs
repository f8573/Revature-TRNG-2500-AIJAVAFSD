const jsonServer = require("json-server");
const seed = require("./db.json");

function createMockServer(data = JSON.parse(JSON.stringify(seed))) {
  const server = jsonServer.create();
  const router = jsonServer.router(data);
  server.use(jsonServer.defaults({ logger: false }));
  server.use(jsonServer.bodyParser);

  // Keep the demo credentials out of catalog responses.
  server.use((req, res, next) => {
    if (/^\/(users|db)(\/|$)/i.test(req.path)) {
      return res.status(404).json({ message: "Not found" });
    }
    next();
  });
  server.post("/auth/login", (req, res) => {
    const email = String(req.body?.email || "").trim().toLowerCase();
    const password = req.body?.password;
    const user = router.db.get("users").find({ email }).value();
    if (!user || typeof password !== "string" || user.password !== password) {
      return res.status(401).json({ message: "Invalid email or password" });
    }
    return res.json({ user: { id: user.id, name: user.name, email: user.email } });
  });
  server.use(router);
  return server;
}

if (require.main === module) {
  const port = Number(process.env.PORT || 3001);
  createMockServer().listen(port, () => console.log("TableTrail mock API listening on port " + port));
}

module.exports = { createMockServer };
