import Sidebar from "../components/Sidebar";
import Header from "../components/Header";

export default function MainLayout({ children, user, logout }) {
  return (
    <div className="flex h-screen">
      <Sidebar user={user} />

      <div className="flex-1 flex flex-col bg-gray-100">
        {/* ✅ PASAMOS logout, NO setUser */}
        <Header user={user} logout={logout} />

        <main className="flex-1 p-6 overflow-auto">
          {children}
        </main>
      </div>
    </div>
  );
}
