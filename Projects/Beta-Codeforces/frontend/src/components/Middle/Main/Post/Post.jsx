import React from "react";
import FullText from "../../../Text/FullText";
import {useNavigate} from "react-router-dom";
import CroppedText from "../../../Text/CroppedText";

const Post = ({post, fullPost = false}) => {
    const router = useNavigate()
    return (
        <article>
            <div className="title"><a href="" onClick={(event) => {
                event.preventDefault()
                router('/post/' + post.id)
            }}> {post.title}</a></div>
            <div className="information">By: {post.user.login}</div>
            {fullPost ? <div className="creationTime">Created: {post.creationTime}</div> : null}
            <div className="body">
                {fullPost ? <FullText text={post.text}/>
                    :
                    <CroppedText text={post.text}/>
                }
            </div>
        </article>
    )
}

export default Post;