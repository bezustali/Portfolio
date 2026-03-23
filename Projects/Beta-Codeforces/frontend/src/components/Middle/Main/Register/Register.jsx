import React, {useCallback, useRef, useState} from "react";
import FormBox from '../Form/FormBox';
import FormField from '../Form/FormField';
import ErrorBox from '../Form/ErrorBox';
import ButtonField from '../Form/ButtonField';
import axios from "axios";
import {useNavigate} from "react-router-dom";

const Register = ({setLogin, setUsers}) => {
    const loginInputRef = useRef(null)
    const passwordInputRef = useRef(null)
    const [error, setError] = useState(null)

    const router = useNavigate()

    const onRegister = useCallback(() => {
        const login = loginInputRef.current.value
        const password = passwordInputRef.current.value

        if (login.trim().length === 0 || password.length === 0) {
            setError('Password or login could not be empty')
            return
        }

        axios.post("http://localhost:8080/api/users", {
            login: login,
            password: password
        }).then((response) => {
            const jwt = response.data
            localStorage.setItem("jwt", jwt)
            axios.get("http://localhost:8080/api/jwt", {
                params: {
                    jwt: jwt
                }
            }).then((response) => {
                setUsers(prev => [response.data, ...prev]);
                setLogin(response.data.login)
                router('/');
            }).catch((error) => {
                console.log(error)
            })
        }).catch((error) => {
            setError(error.response.data)
        })

    }, [])


    return (
        <FormBox title='Register' className='register form-box'>
            <form onSubmit={event => {
                event.preventDefault();
                onRegister();
            }}>
                <input type="hidden" name="action" value="enter"/>

                <FormField label="login">
                    <input
                        name="login"
                        ref={loginInputRef}
                        onChange={() => setError(null)}
                    />
                </FormField>

                <FormField label="password">
                    <input
                        name="password"
                        type="password"
                        ref={passwordInputRef}
                        onChange={() => setError(null)}
                    />
                </FormField>

                <ErrorBox error={error}/>

                <ButtonField>
                    <input type="submit" value="Register"/>
                </ButtonField>
            </form>
        </FormBox>
    );
}

export default Register;