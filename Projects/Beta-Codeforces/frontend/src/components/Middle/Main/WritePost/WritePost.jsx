import React, {useRef, useState} from 'react';
import FormBox from "../Form/FormBox";
import FormField from "../Form/FormField";
import ButtonField from "../Form/ButtonField";
import ErrorBox from "../Form/ErrorBox";
import axios from "axios";
import {useNavigate} from "react-router-dom";

const WritePost = ({setPosts}) => {

    const titleInputRef = useRef(null)
    const textInputRef = useRef(null)
    const [error, setError] = useState(null)

    const router = useNavigate()

    const handleSubmit = (event) => {
        event.preventDefault()
        const title = titleInputRef.current.value
        const text = textInputRef.current.value
        if (title.trim().length === 0 || text.trim().length === 0) {
            setError('Title or text can not be empty')
            return
        }
        axios.get("http://localhost:8080/api/jwt", {
            params: {
                jwt: localStorage.getItem("jwt")
            }
        }).then((response) => {
            const user = response.data
            axios.post("http://localhost:8080/api/posts", {
                user: user,
                title: title,
                text: text
            }).then(() => {
                axios.get("http://localhost:8080/api/posts").then((resp) => {
                    setPosts(resp.data)
                    router('/')
                }).catch((error) => {
                    console.log(error)
                })
            }).catch((error) => {
                setError(error.response.data)
            })
        }).catch((error) => {
            console.log(error)
        })
    }

    return (
        <FormBox title="Write Post" className="form">
            <form onSubmit={handleSubmit}>
                <input type="hidden" name="action" value="writePost"/>
                <FormField label="title">
                    <input
                        autoFocus
                        id="title"
                        name="title"
                        ref={titleInputRef}
                        onChange={() => setError(null)}
                    />
                </FormField>

                <FormField label="text">
                    <textarea
                        id="text"
                        name="text"
                        ref={textInputRef}
                        onChange={() => setError(null)}
                    />
                </FormField>

                <ButtonField>
                    <input type="submit" value="Write"/>
                </ButtonField>

                <ErrorBox error={error}/>
            </form>
        </FormBox>
    );
};

export default WritePost;