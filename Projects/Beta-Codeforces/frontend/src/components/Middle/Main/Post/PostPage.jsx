import React, {useState} from "react";
import Post from "./Post";
import {useParams} from "react-router-dom";
import axios from "axios";

const PostPage = () => {
    const {id} = useParams()
    const [post, setPost] = useState(null);
    const url = "http://localhost:8080/api/post/" + id

    axios.get(url
    ).then((response) => {
        setPost(response.data)
    }).catch((error) => {
        console.log(error)
    })

    return (
        post ? <Post post={post} fullPost={true}/> : <div>No such post.</div>
    );

}

export default PostPage;