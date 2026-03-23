import './App.css';
import Enter from "./components/Middle/Main/Enter/Enter";
import Index from "./components/Middle/Main/Index/Index";
import React, {useEffect, useState} from "react";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import Application from "./Application";
import axios from "axios";
import Users from "./components/Middle/Main/Users/Users";
import NotFound from "./components/Middle/Main/NotFound/NotFound";
import RequireAuth from "./RequireAuth";
import Register from "./components/Middle/Main/Register/Register";
import WritePost from "./components/Middle/Main/WritePost/WritePost";
import PostPage from "./components/Middle/Main/Post/PostPage";

function App() {

    const [login, setLogin] = useState(null)
    const [users, setUsers] = useState([])
    const [posts, setPosts] = useState([])


    useEffect(() => {
        if (localStorage.getItem("jwt")) {
            axios.get("http://localhost:8080/api/jwt", {
                params: {
                    jwt: localStorage.getItem("jwt")
                }
            }).then((response) => {
                localStorage.setItem("login", response.data.login);
                setLogin(response.data.login)
            }).catch((error) => {
                console.log(error)
            })
        }
    }, []);

    useEffect(() => {
        axios.get("http://localhost:8080/api/users").then((response) => {
            setUsers(response.data)
        }).catch((error) => {
            console.log(error)
        })
    }, []);

    useEffect(() => {
        axios.get("http://localhost:8080/api/posts").then((response) => {
            setPosts(response.data)
        }).catch((error) => {
            console.log(error)
        })
    }, []);

    return (
        <div className="App">
            <BrowserRouter>
                <Routes>
                    <Route
                        index={true}
                        element={<Application setLogin={setLogin} login={login} posts={posts}
                                              page={<Index posts={posts}/>}/>}
                    />
                    <Route
                        exact path={'/enter'}
                        element={<Application login={login} posts={posts} page={<Enter setLogin={setLogin}/>}/>}
                    />
                    <Route
                        exact path={'/register'}
                        element={<Application login={login} posts={posts}
                                              page={<Register setLogin={setLogin} setUsers={setUsers}/>}/>}
                    />
                    <Route
                        exact path={'/users'}
                        element={<Application login={login} setLogin={setLogin} posts={posts}
                                              page={<RequireAuth login={login} page={<Users users={users}/>}/>}
                        />}
                    />
                    <Route
                        exact path={'/writePost'}
                        element={<Application login={login} setLogin={setLogin} posts={posts}
                                              page={<RequireAuth login={login}
                                                                 page={<WritePost setPosts={setPosts}/>}/>}
                        />}
                    />
                    <Route
                        exact path={'/post/:id'}
                        element={<Application login={login} setLogin={setLogin} posts={posts}
                                              page={<PostPage/>}/>}
                    />
                    <Route
                        exact path={'*'}
                        element={<Application page={<NotFound/>}/>}
                    />
                </Routes>
            </BrowserRouter>
        </div>
    );
}

export default App;
