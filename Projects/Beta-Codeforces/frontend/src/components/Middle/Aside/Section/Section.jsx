import React from 'react';
import {useNavigate} from "react-router-dom";
import CroppedText from "../../../Text/CroppedText";

const Section = ({post}) => {
    const route = useNavigate()
    return (
        <section>
            <div className="header">
                {post.title}
            </div>
            <div className="body">
                <CroppedText text={post.text}/>
            </div>
            <div className="footer">
                <a href="" onClick={(event) => {
                    event.preventDefault()
                    route('/post/' + post.id)
                }}>View all</a>
            </div>
        </section>
    );
};

export default Section;