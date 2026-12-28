
import { createContext, useContext, useState } from "react";
import axiosInstance from "../api/axiosInstance";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [token, setToken] = useState(
        () => localStorage.getItem("token")
    );

    const [user, setUser] = useState(() => {
        const savedUser = localStorage.getItem("user");
        return savedUser ? JSON.parse(savedUser) : null;
    });


    const login = async (email, password) => {
        const response = await axiosInstance.post("/auth/login", {
            email,
            password,
        });

        const authData = response.data;

        localStorage.setItem("token", authData.token);

        const userData = {
            userId: authData.userId,
            name: authData.name,
            email: authData.email,
            role: authData.role,
            tokenType: authData.tokenType,
        };

        localStorage.setItem("user", JSON.stringify(userData));

        setToken(authData.token);
        setUser(userData);
    };


    const logout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("user");

        setToken(null);
        setUser(null);
    };

    return (
        <AuthContext.Provider
            value={{
                token,
                user,
                login,
                logout,
                isAuthenticated: !!token,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    return useContext(AuthContext);
}
